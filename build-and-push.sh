#!/bin/bash
# meco：本地构建并推送 Docker 镜像，推送成功后可选择发布到线上 K8s。
# 可被 source 以供测试（不会自动执行主流程）。
set -e
set -o pipefail

# ==========================================
# 默认配置（可用环境变量覆盖；测试时可注入命令路径）
# ==========================================
REGISTRY="${REGISTRY:-registry.cn-beijing.aliyuncs.com}"
NAMESPACE="${NAMESPACE:-zorigt}"
IMAGE_NAME="${IMAGE_NAME:-meco}"
DOCKER_USER="${DOCKER_USER:-eastmod@163.com}"
JAR_NAME="${JAR_NAME:-meco-0.0.1-SNAPSHOT.jar}"

# 目标运行平台架构（Mac Apple Silicon 必须指定 linux/amd64，以确保云端 K8s/Linux 正常运行）
PLATFORM="${PLATFORM:-linux/amd64}"

SSH_HOST="${SSH_HOST:-root@106.15.197.97}"
K8S_NAMESPACE="${K8S_NAMESPACE:-east-mod-prod}"
K8S_DEPLOYMENT="${K8S_DEPLOYMENT:-meco}"
# K8S_CONTAINER 可选；未设置时从 Deployment 自动发现。多个容器时必须显式指定。
ROLLOUT_TIMEOUT="${ROLLOUT_TIMEOUT:-180s}"

DOCKER="${DOCKER:-docker}"
SUDO="${SUDO:-sudo}"
USE_SUDO_DOCKER=0
if [ -z "${MVN:-}" ]; then
    if command -v mvn >/dev/null 2>&1; then
        MVN="mvn"
    elif [ -x "${HOME}/.sdkman/candidates/maven/current/bin/mvn" ]; then
        MVN="${HOME}/.sdkman/candidates/maven/current/bin/mvn"
    else
        MVN="mvn"
    fi
fi
SSH="${SSH:-ssh}"
OPEN_BIN="${OPEN_BIN:-open}"
DATE_BIN="${DATE_BIN:-date}"

run_docker() {
    if [ "${USE_SUDO_DOCKER}" = "1" ]; then
        "${SUDO}" "${DOCKER}" "$@"
    else
        "${DOCKER}" "$@"
    fi
}

usage() {
    cat <<'EOF'
用法: ./build-and-push.sh [标签]

本地 Maven 打包并构建 linux/amd64 镜像，推送到阿里云容器镜像仓库。
推送成功后会询问是否发布到线上 Kubernetes；默认不发布。

参数:
  标签    可选。默认为当前时间戳（例如 20261128093500）。
          同时总会再推送一份 :latest。若传入 latest，还会额外生成一个
          时间戳标签；线上发布只用该不可变标签，不会发布 :latest。
  -h, --help
          显示本说明并退出。

环境变量:
  ALIYUN_DOCKER_PASSWORD  可选（若本地 Docker 尚未登录该仓库则必填），阿里云镜像仓库密码。
  K8S_CONTAINER           可选。Deployment 有多个容器时必须指定，避免误更新 sidecar。
  ROLLOUT_TIMEOUT         可选，等待滚动发布的超时时间，默认 180s。

示例:
  ./build-and-push.sh
  ./build-and-push.sh v1.2.0
EOF
}

# 将参数安全地包成单引号字符串，供远程 shell 使用。
sh_quote() {
    printf "'%s'" "$(printf '%s' "$1" | sed "s/'/'\\\\''/g")"
}

validate_image_tag() {
    local tag="$1"
    if [ -z "$tag" ] || [ "${#tag}" -gt 128 ]; then
        echo "❌ 错误: 非法镜像标签: '${tag}'（不能为空，且最长 128 个字符）"
        return 1
    fi
    case "$tag" in
        -*|.*)
            echo "❌ 错误: 非法镜像标签: '${tag}'（不能以 '.' 或 '-' 开头）"
            return 1
            ;;
    esac
    if ! printf '%s' "$tag" | grep -Eq '^[A-Za-z0-9_][A-Za-z0-9_.-]*$'; then
        echo "❌ 错误: 非法镜像标签: '${tag}'（只允许字母、数字、下划线、点、中划线）"
        return 1
    fi
    return 0
}

# 线上发布必须使用不可变标签。传入 latest 时改为时间戳标签。
immutable_image_tag() {
    local tag="$1"
    if [ "$tag" = "latest" ]; then
        "${DATE_BIN}" +%Y%m%d%H%M%S
    else
        printf '%s\n' "$tag"
    fi
}

image_ref_is_mutable_latest() {
    local image="$1"
    case "$image" in
        *:latest) return 0 ;;
        *) return 1 ;;
    esac
}

# 测试钩子：FORCE_STDIN_TTY=1/0 可强制视为交互/非交互，生产环境请不要设置。
is_interactive_stdin() {
    if [ "${FORCE_STDIN_TTY:-}" = "1" ]; then
        return 0
    fi
    if [ "${FORCE_STDIN_TTY:-}" = "0" ]; then
        return 1
    fi
    [ -t 0 ]
}

# 仅 y / yes（大小写不敏感，忽略首尾空白）视为明确同意。
parse_deploy_answer() {
    local answer
    answer=$(printf '%s' "$1" | tr -d '[:space:]' | tr '[:upper:]' '[:lower:]')
    case "$answer" in
        y|yes) printf 'yes\n' ;;
        *) printf 'no\n' ;;
    esac
}

print_deploy_plan() {
    local image="$1"
    echo "=================================================="
    echo "是否将本次构建发布到线上？"
    echo "  SSH 目标:     ${SSH_HOST}"
    echo "  命名空间:     ${K8S_NAMESPACE}"
    echo "  Deployment:   ${K8S_DEPLOYMENT}"
    echo "  发布镜像:     ${image}"
    echo "说明: 将使用上面的精确版本，不会使用可变的 :latest。"
    echo "默认不发布。直接回车、输入 n，或非交互/EOF 都会跳过。"
    echo "只有输入 y 或 yes 才会发布。"
    echo "=================================================="
    printf '是否发布到线上？[y/N] '
}

# 返回 0 表示应发布；1 表示跳过。空输入、EOF、非交互、非 yes 都不会发布。
confirm_prod_deploy() {
    local image="$1"
    local answer
    if ! is_interactive_stdin; then
        echo "当前不是交互式终端（非交互模式），已跳过线上发布。"
        return 1
    fi
    print_deploy_plan "$image"
    if ! IFS= read -r answer; then
        echo
        echo "未收到输入（EOF），已跳过线上发布。"
        return 1
    fi
    if [ "$(parse_deploy_answer "$answer")" = "yes" ]; then
        echo "已确认，开始发布..."
        return 0
    fi
    echo "已跳过线上发布。"
    return 1
}

run_remote() {
    local remote_cmd="$1"
    "${SSH}" "${SSH_HOST}" "$remote_cmd"
}

# 输出 name=image，每行一个容器。
remote_list_containers() {
    local jp='{range .spec.template.spec.containers[*]}{.name}{"="}{.image}{"\n"}{end}'
    run_remote "kubectl -n $(sh_quote "$K8S_NAMESPACE") get deployment $(sh_quote "$K8S_DEPLOYMENT") -o jsonpath=$(sh_quote "$jp")"
}

# 从 name=image 列表中选出要更新的容器名。多个容器且未配置时拒绝猜测。
pick_container() {
    local entries="$1"
    local configured="${K8S_CONTAINER:-}"
    local names=""
    local count=0
    local first=""
    local name
    local line
    local found=0

    while IFS= read -r line || [ -n "$line" ]; do
        [ -z "$line" ] && continue
        name="${line%%=*}"
        [ -z "$name" ] && continue
        count=$((count + 1))
        if [ -n "$names" ]; then
            names="${names} ${name}"
        else
            names="${name}"
        fi
        if [ -z "$first" ]; then
            first="${name}"
        fi
        if [ -n "$configured" ] && [ "$name" = "$configured" ]; then
            found=1
        fi
    done <<EOF
${entries}
EOF

    if [ "$count" -eq 0 ]; then
        echo "❌ 错误: Deployment ${K8S_DEPLOYMENT} 没有可识别的容器。" >&2
        return 1
    fi

    if [ -n "$configured" ]; then
        if [ "$found" -ne 1 ]; then
            echo "❌ 错误: 已设置 K8S_CONTAINER=${configured}，但不在 Deployment 的容器列表中: ${names}" >&2
            return 1
        fi
        printf '%s\n' "$configured"
        return 0
    fi

    if [ "$count" -eq 1 ]; then
        printf '%s\n' "$first"
        return 0
    fi

    echo "❌ 错误: Deployment ${K8S_DEPLOYMENT} 有多个容器，为避免误更新 sidecar，请显式指定容器名后重试：" >&2
    echo "   export K8S_CONTAINER=<容器名>" >&2
    echo "   当前容器: ${names}" >&2
    return 1
}

image_for_container() {
    local entries="$1"
    local container="$2"
    local line name image
    while IFS= read -r line || [ -n "$line" ]; do
        [ -z "$line" ] && continue
        name="${line%%=*}"
        image="${line#*=}"
        if [ "$name" = "$container" ]; then
            printf '%s\n' "$image"
            return 0
        fi
    done <<EOF
${entries}
EOF
    return 1
}

print_rollback_guidance() {
    local container="$1"
    local previous_image="$2"
    echo "=================================================="
    echo "❌ 发布未成功完成。脚本不会自动回滚，请按需手动处理："
    echo "  查看发布历史:"
    echo "    ssh ${SSH_HOST} kubectl -n ${K8S_NAMESPACE} rollout history deployment/${K8S_DEPLOYMENT}"
    echo "  回滚到上一版本:"
    echo "    ssh ${SSH_HOST} kubectl -n ${K8S_NAMESPACE} rollout undo deployment/${K8S_DEPLOYMENT}"
    echo "  等待回滚完成:"
    echo "    ssh ${SSH_HOST} kubectl -n ${K8S_NAMESPACE} rollout status deployment/${K8S_DEPLOYMENT} --timeout=${ROLLOUT_TIMEOUT}"
    if [ -n "$previous_image" ] && [ -n "$container" ]; then
        echo "  或恢复为更新前的镜像 ${previous_image}:"
        echo "    ssh ${SSH_HOST} kubectl -n ${K8S_NAMESPACE} set image deployment/${K8S_DEPLOYMENT} ${container}=${previous_image}"
    fi
    echo "=================================================="
}

deploy_to_prod() {
    local image="$1"
    local entries container previous_image

    if image_ref_is_mutable_latest "$image"; then
        echo "❌ 错误: 拒绝将可变标签 :latest 发布到线上。请使用精确版本标签。"
        return 1
    fi

    echo "📡 正在连接 ${SSH_HOST}，准备发布..."
    if ! entries=$(remote_list_containers); then
        echo "❌ 错误: 无法通过 SSH 读取 ${SSH_HOST} 上 ${K8S_NAMESPACE}/${K8S_DEPLOYMENT} 的容器列表。"
        echo "   请检查 SSH 连接、主机密钥，以及远端 kubectl 是否可用。"
        return 1
    fi

    if ! container=$(pick_container "$entries"); then
        return 1
    fi
    echo "👉 目标容器: ${container}"

    previous_image=""
    previous_image=$(image_for_container "$entries" "$container") || previous_image=""
    if [ -n "$previous_image" ]; then
        echo "👉 当前镜像: ${previous_image}"
    fi
    echo "👉 更新为:   ${image}"

    if ! run_remote "kubectl -n $(sh_quote "$K8S_NAMESPACE") set image $(sh_quote "deployment/${K8S_DEPLOYMENT}") $(sh_quote "${container}=${image}")"; then
        echo "❌ 错误: kubectl set image 失败。"
        print_rollback_guidance "$container" "$previous_image"
        return 1
    fi

    if ! run_remote "kubectl -n $(sh_quote "$K8S_NAMESPACE") rollout status $(sh_quote "deployment/${K8S_DEPLOYMENT}") --timeout=$(sh_quote "$ROLLOUT_TIMEOUT")"; then
        echo "❌ 错误: 发布已提交，但在 ${ROLLOUT_TIMEOUT} 内未达到就绪状态。"
        print_rollback_guidance "$container" "$previous_image"
        return 1
    fi

    echo "🎉 线上发布完成: ${K8S_NAMESPACE}/${K8S_DEPLOYMENT} (${container}) -> ${image}"
    return 0
}

ensure_docker_running() {
    local docker_err
    if docker_err=$("${DOCKER}" info 2>&1 >/dev/null); then
        USE_SUDO_DOCKER=0
        return 0
    fi
    if printf '%s' "${docker_err}" | grep -iq 'permission denied' && command -v "${SUDO}" >/dev/null 2>&1; then
        echo "🔐 检测到当前用户无 Docker 权限，自动切换为 sudo docker..."
        USE_SUDO_DOCKER=1
        if run_docker info >/dev/null 2>&1; then
            echo "✅ sudo docker 已就绪！"
            return 0
        fi
    fi
    echo "❌ 错误: Docker 守护进程未启动，正在尝试启动 Docker Desktop..."
    "${OPEN_BIN}" -a Docker || true
    echo "⏳ 等待 Docker 启动中（约 15 秒）..."
    local i
    for i in {1..30}; do
        if run_docker info >/dev/null 2>&1; then
            echo "✅ Docker 守护进程已就绪！"
            return 0
        fi
        sleep 2
    done
    echo "❌ 无法连接到 Docker。请确保 Docker 守护进程已启动后再运行此脚本。"
    return 1
}

login_registry() {
    if [ -n "${ALIYUN_DOCKER_PASSWORD:-}" ]; then
        echo "🔑 正在登录阿里云镜像仓库 (${REGISTRY})..."
        printf '%s\n' "${ALIYUN_DOCKER_PASSWORD}" | run_docker login --username "${DOCKER_USER}" --password-stdin "${REGISTRY}"
        return 0
    fi
    if [ -f "${HOME}/.docker/config.json" ] && grep -Fq "${REGISTRY}" "${HOME}/.docker/config.json"; then
        echo "🔑 检测到本地 Docker 已保存 ${REGISTRY} 凭证，复用现有登录状态。"
        return 0
    fi
    echo "❌ 错误: 请先 export ALIYUN_DOCKER_PASSWORD=<阿里云镜像仓库密码>（或先手动 docker login ${REGISTRY}）"
    return 1
}

resolve_java_env() {
    local java_ver_line major cand
    if [ -n "${JAVA_HOME:-}" ] && [ -x "${JAVA_HOME}/bin/java" ]; then
        java_ver_line=$("${JAVA_HOME}/bin/java" -version 2>&1 | head -n 1)
    elif command -v java >/dev/null 2>&1; then
        java_ver_line=$(java -version 2>&1 | head -n 1)
    else
        java_ver_line=""
    fi

    major=$(printf '%s' "$java_ver_line" | sed -nE 's/.*version "([0-9]+).*/\1/p')
    if [ -z "$major" ] || [ "$major" -lt 11 ]; then
        for cand in "${HOME}"/.sdkman/candidates/java/11* "${HOME}"/.sdkman/candidates/java/17* "${HOME}"/.sdkman/candidates/java/21*; do
            if [ -d "$cand" ] && [ -x "$cand/bin/java" ]; then
                export JAVA_HOME="$cand"
                java_ver_line=$("${JAVA_HOME}/bin/java" -version 2>&1 | head -n 1)
                major=$(printf '%s' "$java_ver_line" | sed -nE 's/.*version "([0-9]+).*/\1/p')
                echo "☕ 自动切换 JAVA_HOME=${JAVA_HOME} (Java ${major})"
                break
            fi
        done
    fi

    # JDK 16+ 编译旧版 Lombok 需要打开 jdk.compiler 模块
    if [ -n "$major" ] && [ "$major" -ge 16 ]; then
        export MAVEN_OPTS="${MAVEN_OPTS:-} --add-opens=jdk.compiler/com.sun.tools.javac.processing=ALL-UNNAMED --add-opens=jdk.compiler/com.sun.tools.javac.tree=ALL-UNNAMED --add-opens=jdk.compiler/com.sun.tools.javac.util=ALL-UNNAMED --add-opens=jdk.compiler/com.sun.tools.javac.code=ALL-UNNAMED --add-opens=jdk.compiler/com.sun.tools.javac.model=ALL-UNNAMED --add-opens=jdk.compiler/com.sun.tools.javac.parser=ALL-UNNAMED --add-opens=jdk.compiler/com.sun.tools.javac.comp=ALL-UNNAMED --add-opens=jdk.compiler/com.sun.tools.javac.file=ALL-UNNAMED --add-opens=jdk.compiler/com.sun.tools.javac.jvm=ALL-UNNAMED --add-opens=jdk.compiler/com.sun.tools.javac.main=ALL-UNNAMED"
    fi
}

maven_package() {
    resolve_java_env
    echo "☕ 正在执行 Maven 打包 (mvn clean package -Dmaven.test.skip=true)..."
    "${MVN}" clean package -Dmaven.test.skip=true
    if [ ! -f "target/${JAR_NAME}" ]; then
        echo "❌ 错误: 未在 target 目录下找到 ${JAR_NAME}，打包可能失败！"
        return 1
    fi
}

prepare_docker_context() {
    echo "📋 准备 Docker 构建上下文..."
    cp "target/${JAR_NAME}" "docker/${JAR_NAME}"
}

build_images() {
    local version_image="$1"
    local latest_image="$2"
    echo "🐳 正在构建 Docker 镜像 (${PLATFORM})..."
    # 阿里云 ACR 个人版不支持 BuildKit 默认附带的 OCI attestation 清单
    # （application/vnd.oci.empty.v1+json），若当前 Docker 支持则显式关闭。
    if run_docker build --help 2>&1 | grep -Fq -- '--provenance'; then
        run_docker build --provenance=false --sbom=false --platform "${PLATFORM}" -t "${version_image}" -t "${latest_image}" docker/
    else
        run_docker build --platform "${PLATFORM}" -t "${version_image}" -t "${latest_image}" docker/
    fi
}

cleanup_jar() {
    rm -f "docker/${JAR_NAME}"
}

push_images() {
    local version_image="$1"
    local latest_image="$2"
    echo "📤 正在推送镜像: ${version_image} ..."
    run_docker push "${version_image}"
    if [ "${version_image}" != "${latest_image}" ]; then
        echo "📤 正在推送镜像: ${latest_image} ..."
        run_docker push "${latest_image}"
    fi
}

main() {
    local tag version_tag version_image latest_image
    local script_dir

    case "${1:-}" in
        -h|--help)
            usage
            return 0
            ;;
    esac

    tag="${1:-$("${DATE_BIN}" +%Y%m%d%H%M%S)}"
    validate_image_tag "$tag"
    version_tag=$(immutable_image_tag "$tag")
    validate_image_tag "$version_tag"

    version_image="${REGISTRY}/${NAMESPACE}/${IMAGE_NAME}:${version_tag}"
    latest_image="${REGISTRY}/${NAMESPACE}/${IMAGE_NAME}:latest"

    script_dir="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
    cd "${script_dir}"

    echo "=================================================="
    echo "🚀 开始构建并推送 ${IMAGE_NAME}"
    echo "📦 版本镜像: ${version_image}"
    echo "📦 latest:   ${latest_image}"
    echo "📦 架构平台: ${PLATFORM}"
    if [ "$tag" = "latest" ]; then
        echo "⚠️  你指定的标签是可变的 latest，已同时生成不可变标签 ${version_tag}，线上发布将只使用该不可变标签。"
    fi
    echo "=================================================="

    ensure_docker_running
    login_registry
    maven_package
    prepare_docker_context
    build_images "$version_image" "$latest_image"
    cleanup_jar
    push_images "$version_image" "$latest_image"

    echo "=================================================="
    echo "🎉 构建并推送完成！"
    echo "👉 版本标签: ${version_image}"
    echo "👉 最新标签: ${latest_image}"
    echo "=================================================="

    if confirm_prod_deploy "$version_image"; then
        deploy_to_prod "$version_image"
    fi
}

# 仅在直接执行时进入主流程；被 source 时只加载函数，便于测试。
if [ "${BASH_SOURCE[0]}" = "$0" ]; then
    main "$@"
fi
