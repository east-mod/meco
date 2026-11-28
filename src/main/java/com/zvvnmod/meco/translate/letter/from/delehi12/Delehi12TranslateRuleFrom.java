package com.zvvnmod.meco.translate.letter.from.delehi12;

import com.zvvnmod.meco.translate.annotation.Rule;
import com.zvvnmod.meco.translate.enumeration.CodeType;
import com.zvvnmod.meco.translate.letter.from.LetterTranslateRuleFrom;
import com.zvvnmod.meco.translate.letter.from.delehi.DelehiCodeBlock;
import com.zvvnmod.meco.translate.word.MglUnicodeBlock;
import com.zvvnmod.meco.translate.word.Nature;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.List;

/**
 * Translate rule from Delehi / Almas Mongolian White v1.2.0 (2016.11.07) to Zvvnmod.
 */
@Component
@Rule(CodeType.Delehi_1_2)
public class Delehi12TranslateRuleFrom implements LetterTranslateRuleFrom {

    @Override
    public String getMapperCode(List<Character> pre, List<Character> stuf, String s, Nature nature) {
        String key = adjustKeyForMvsBoundary(pre, stuf, s);
        String result = resolveDevsgerI(pre, key);
        if (result != null) {
            return result;
        }
        result = lookupMapper(pre, key, nature);
        if (result != null) {
            return result;
        }
        if (!key.equals(s)) {
            result = resolveDevsgerI(pre, s);
            if (result != null) {
                return result;
            }
            return lookupMapper(pre, s, nature);
        }
        return null;
    }

    private String adjustKeyForMvsBoundary(List<Character> pre, List<Character> stuf, String s) {
        String key = s;
        // In v1.2.0, MVS (U+180E) acts as a joining break: a preceding letter takes its final form,
        // and a following letter (when not part of a valid X+MVS+a/e rule) takes its initial form.
        if (!CollectionUtils.isEmpty(stuf) && stuf.get(0) == '\u180e'
                && !key.endsWith("\u0020") && !key.endsWith("\u180e")) {
            key = key + "\u0020";
        }
        if (!CollectionUtils.isEmpty(pre) && pre.get(pre.size() - 1) == '\u180e'
                && !key.startsWith("\u0020") && !key.startsWith("\u180e")) {
            key = "\u0020" + key;
        }
        return key;
    }

    private String lookupMapper(List<Character> pre, String s, Nature nature) {
        String result = FromDelehi12CodeMapper.mapper.get(s);
        if (result != null) {
            return result;
        }
        // For nature-dependent h/g forms in v1.2.0, the nearest preceding non-neutral vowel
        // governs masculine vs feminine (e.g. mixed-harmony loanwords like ᠲᠠᠢᠽᠥ᠋ᠡᠭ -> g_32).
        Nature effectiveNature = resolveEffectiveNature(pre, nature);
        if (effectiveNature.equals(Nature.CHAGH)) {
            return FromDelehi12CodeMapper.chaghMapper.get(s);
        } else if (effectiveNature.equals(Nature.HUNDII)) {
            return FromDelehi12CodeMapper.hundiiMapper.get(s);
        } else {
            return FromDelehi12CodeMapper.saarmag.get(s);
        }
    }

    private Nature resolveEffectiveNature(List<Character> pre, Nature fallback) {
        if (!CollectionUtils.isEmpty(pre)) {
            for (int i = pre.size() - 1; i >= 0; i--) {
                Nature n = MglUnicodeBlock.getCodeNature(pre.get(i));
                if (!n.equals(Nature.SAARMAG)) {
                    return n;
                }
            }
        }
        return fallback;
    }

    private String resolveDevsgerI(List<Character> pre, String s) {
        if (!s.equals("\u1822")) {
            return null;
        }
        if (CollectionUtils.isEmpty(pre)) {
            return null;
        }
        Character c = pre.get(pre.size() - 1);
        for (char c1 : FromDelehi12CodeMapper.doubleIEhishig) {
            if (c1 == c) {
                return "\ue006\ue006";
            }
        }
        return null;
    }

    @Override
    public boolean contains(String s) {
        if (FromDelehi12CodeMapper.mapper.containsKey(s)) {
            return true;
        }
        return FromDelehi12CodeMapper.chaghMapper.containsKey(s);
    }

    @Override
    public Nature getCodeNature(char c) {
        return MglUnicodeBlock.getCodeNature(c);
    }

    private static boolean isExtendedMongolianLetter(char c) {
        return c >= '\u1840' && c <= '\u1842';
    }

    @Override
    public boolean isTranslateCodePoint(char c) {
        return MglUnicodeBlock.isNormalLetter(c) || isExtendedMongolianLetter(c) ||
                MglUnicodeBlock.isFreeVariationSelector(c) ||
                MglUnicodeBlock.isVowelSeparator(c) || DelehiCodeBlock.isWordConnector(c) ||
                MglUnicodeBlock.otherMongolianCode(c);
    }

    @Override
    public boolean isWordCodePoint(char c) {
        return MglUnicodeBlock.isNormalLetter(c) || isExtendedMongolianLetter(c) ||
                MglUnicodeBlock.isFreeVariationSelector(c) ||
                MglUnicodeBlock.isVowelSeparator(c) || MglUnicodeBlock.otherMongolianCode(c);
    }
}
