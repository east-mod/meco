package com.zvvnmod.meco.translate.letter.to.delehi12;

import com.zvvnmod.meco.common.MecoException;
import com.zvvnmod.meco.common.Strings;
import com.zvvnmod.meco.translate.annotation.Rule;
import com.zvvnmod.meco.translate.enumeration.CodeType;
import com.zvvnmod.meco.translate.exception.TranslateState;
import com.zvvnmod.meco.translate.letter.to.LetterTranslateRuleTo;
import com.zvvnmod.meco.translate.letter.to.MapperResult;
import com.zvvnmod.meco.translate.word.MglUnicodeBlock;
import com.zvvnmod.meco.translate.word.ShapeWord;
import com.zvvnmod.meco.translate.word.ShapeWordFragment;
import com.zvvnmod.meco.translate.word.ZvvnModUnicodeBlock;
import org.springframework.stereotype.Component;

/**
 * Translate rule from Zvvnmod to Delehi / Almas Mongolian White v1.2.0 (2016.11.07).
 */
@Component
@Rule(CodeType.Delehi_1_2)
public class Delehi12TranslateRuleTo implements LetterTranslateRuleTo {

    @Override
    public void getMapperCode(StringBuilder builder, ShapeWord zvvnModWord) {
        String s = "";
        for (ShapeWordFragment wordFragment : zvvnModWord.getWordFragments()) {
            s = get(s, wordFragment.getKey());
            if (s == null) {
                throw new MecoException(TranslateState.NOT_FOUNT_IN_MAPPER_RULE.getCode(),
                        "Not fount the string " + wordFragment.getContent() + " in mapper rule");
            }
        }
        if (s.charAt(0) == '\u202f' && !Strings.isEmpty(builder) && builder.charAt(builder.length() - 1) == '\u0020') {
            builder.deleteCharAt(builder.length() - 1);
        }
        builder.append(s);
    }

    private String get(String preLetterCodes, String s) {
        if (Strings.isEmpty(preLetterCodes) && "\ue00e".equals(s)) {
            return "\u1822\u180b";
        }
        MapperResult result = resolveUe00c(preLetterCodes, s);
        if (result.isRet()) {
            return result.getSb();
        }
        String mapped = ToDelehi12CodeMapper.mapper.get(s);
        if (mapped == null) {
            return null;
        }
        return concatAnd202f(preLetterCodes, mapped);
    }

    @Override
    public boolean contains(String s) {
        return ToDelehi12CodeMapper.mapper.containsKey(s);
    }

    @Override
    public boolean isTranslateCodePoint(char c) {
        return ZvvnModUnicodeBlock.zvvnModCodes.contains(c);
    }

    private MapperResult resolveUe00c(String preLetterCodes, String s) {
        if (!s.equals("\ue00c")) {
            return new MapperResult(false);
        }
        if (Strings.isEmpty(preLetterCodes)) {
            return new MapperResult(true, preLetterCodes + "\u1820");
        }
        Character c = preLetterCodes.charAt(preLetterCodes.length() - 1);
        if (MglUnicodeBlock.isTraditionalEhshig(c)) {
            return new MapperResult(true, preLetterCodes + "\u1828");
        }
        return new MapperResult(true, preLetterCodes + "\u1820");
    }

    private String concatAnd202f(String s0, String s1) {
        if (s1.charAt(0) == '\u202f' && s0.length() > 0 && s0.charAt(s0.length() - 1) == '\u0020') {
            return s0.substring(0, s0.length() - 1) + s1;
        }
        return s0 + s1;
    }
}
