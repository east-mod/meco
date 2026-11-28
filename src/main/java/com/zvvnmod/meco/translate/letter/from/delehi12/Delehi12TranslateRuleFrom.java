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
        String result = resolveDevsgerI(pre, s);
        if (result != null) {
            return result;
        }
        result = FromDelehi12CodeMapper.mapper.get(s);
        if (result != null) {
            return result;
        }
        if (nature.equals(Nature.CHAGH)) {
            return FromDelehi12CodeMapper.chaghMapper.get(s);
        } else if (nature.equals(Nature.HUNDII)) {
            return FromDelehi12CodeMapper.hundiiMapper.get(s);
        } else {
            return FromDelehi12CodeMapper.saarmag.get(s);
        }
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
