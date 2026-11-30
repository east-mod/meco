package com.zvvnmod.meco;

import com.zvvnmod.meco.translate.enumeration.CodeType;
import com.zvvnmod.meco.translate.letter.from.LetterFromTranslator;
import com.zvvnmod.meco.translate.letter.from.delehi.DelehiTranslateRuleFrom;
import com.zvvnmod.meco.translate.letter.from.delehi12.Delehi12TranslateRuleFrom;
import com.zvvnmod.meco.translate.letter.to.LetterToTranslator;
import com.zvvnmod.meco.translate.letter.to.delehi12.Delehi12TranslateRuleTo;
import com.zvvnmod.meco.translate.shape.ShapeTranslator;
import com.zvvnmod.meco.translate.shape.to.z52.Z52TranslateRuleTo;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class Delehi12TranslateTest {

    private final DelehiTranslateRuleFrom from11 = new DelehiTranslateRuleFrom();
    private final Delehi12TranslateRuleFrom from12 = new Delehi12TranslateRuleFrom();
    private final Delehi12TranslateRuleTo to12 = new Delehi12TranslateRuleTo();
    private final Z52TranslateRuleTo toZ52 = new Z52TranslateRuleTo();

    private String from12ToZ52(String s) {
        String zv = new LetterFromTranslator(from12).translate(s);
        return new ShapeTranslator(toZ52).translate(zv);
    }

    private String from11ToZ52(String s) {
        String zv = new LetterFromTranslator(from11).translate(s);
        return new ShapeTranslator(toZ52).translate(zv);
    }

    @Test
    void testCodeTypeLookup() {
        assertEquals(CodeType.Delehi_1_2, CodeType.get("delehi_1_2"));
        assertEquals(CodeType.Delehi_1_2, CodeType.get("DELEHI_1_2"));
        assertEquals(CodeType.Delehi, CodeType.get("delehi"));
    }

    @Test
    void testV12SuffixesNoFvsLeaks() {
        // ᠳ᠋ᠦ᠍ (d+FVS1+ue+FVS3) -> ᢙᡳ (round belly, no \u180d leak)
        String du = from12ToZ52("\u1821\u182d\u1826\u1828\u202f\u1833\u180b\u1826\u180d");
        assertFalse(du.contains("\u180d"), "Should not leak FVS3: " + du);
        assertTrue(du.endsWith(" \u1899\u1873"), "Expected d + round belly: " + du);

        // ᠲᠦ᠍ (t+ue+FVS3) -> ᢘᡳ (round belly, no \u180d leak)
        String tu = from12ToZ52("\u182d\u1821\u1837\u202f\u1832\u1826\u180d");
        assertFalse(tu.contains("\u180d"), "Should not leak FVS3: " + tu);
        assertTrue(tu.endsWith(" \u1898\u1873"), "Expected t + round belly: " + tu);

        // ᠬᠦ᠌ (h+ue+FVS2) -> ᢋᡭ (no shelb, no \u180c leak)
        String hu = from12ToZ52("\u182c\u1826\u180c");
        assertFalse(hu.contains("\u180c"), "Should not leak FVS2: " + hu);
        assertEquals("\u188b\u186d", hu);
    }

    @Test
    void testV12ShBeforeIAndFvs2() {
        // 2-letter shi stays dotted (L43)
        assertEquals("\u1897\u186b", from12ToZ52("\u1831\u1822"));
        // medial sh+i drops dots (L36), sh+FVS2+i keeps dots
        String dropped = from12ToZ52("\u1820\u1831\u1822");
        String kept = from12ToZ52("\u1820\u1831\u180c\u1822");
        assertFalse(kept.contains("\u180c"));
        assertTrue(dropped.contains("\u1894"), "sh+i should drop dots to s: " + dropped);
        assertTrue(kept.contains("\u1897"), "sh+FVS2+i should keep dotted sh: " + kept);
    }

    @Test
    void testV12InitConsonantFinalRoundVowels() {
        // L42: lu -> tail (\u186d), lu+FVS2 -> round (\u1873)
        assertEquals("\u188f\u186d", from12ToZ52("\u182f\u1824"));
        assertEquals("\u188f\u1873", from12ToZ52("\u182f\u1824\u180c"));
        // Meanwhile Delehi 1.1 remains completely unchanged
        assertEquals("\u188f\u1873", from11ToZ52("\u182f\u1824"));
    }

    @Test
    void testV12InitialDBeforeFinalVowel() {
        // L41: 2-letter da -> d_11 (\u1899), >2-letter dan -> d_10 (\u1898)
        assertEquals("\u1899\u1867", from12ToZ52("\u1833\u1820"));
        assertEquals("\u1898\u186a\u1867", from12ToZ52("\u1833\u1820\u1828"));
        // Delehi 1.1 unchanged
        assertEquals("\u1898\u1867", from11ToZ52("\u1833\u1820"));
    }

    @Test
    void testV12ExtendedLettersLhZhiChi() {
        // ᠯᠣᠪᠰᠠᠩᠷᠠᡁᠪᠠ ᠶ᠋ᠢᠨ (contains U+1841 ᡁ in the middle of the word)
        String z52 = from12ToZ52("\u182f\u1823\u182a\u1830\u1820\u1829\u1837\u1820\u1841\u182a\u1820\u202f\u1836\u180b\u1822\u1828");
        assertFalse(z52.contains("\u1841"), "U+1841 should be translated, not passed through: " + z52);
        assertEquals("\u188f\u186d\u1873\u1894\u186a\u186a\u188a\u189e\u186a\u18a8\u1873\u186a\u1868 \u186c\u186c\u1867", z52);

        // U+1840 (ᡀ) LHA -> ᢏᢨ
        String lh = from12ToZ52("\u1840\u1820\u1830\u1820");
        assertFalse(lh.contains("\u1840"));
        assertTrue(lh.startsWith("\u188f\u18a8"), "Expected LHA -> ᢏᢨ: " + lh);
    }

    @Test
    void testV12FinalAndMedialAEFvs1() {
        // ᠪᠧᠲ᠋ᠠ᠋ -> ᡳᢟᢘᡨ (final a+FVS1 -> left-turning tail \u1868, no \u180b leak)
        assertEquals("\u1873\u189f\u1898\u1868", from12ToZ52("\u182a\u1827\u1832\u180b\u1820\u180b"));
        // ᠨᠠ᠋ / ᠨᠡ᠋ -> ᡯᡨ
        assertEquals("\u186f\u1868", from12ToZ52("\u1828\u1820\u180b"));
        assertEquals("\u186f\u1868", from12ToZ52("\u1828\u1821\u180b"));
        // ᠨᠠ᠋ᠨ -> medial a+FVS1 (double tooth)
        assertEquals("\u186f\u186a\u186a\u1867", from12ToZ52("\u1828\u1820\u180b\u1828"));
        // Bowed consonant + final a/e + FVS1 (no \u180b leak)
        for (String w : new String[]{
                "\u1820\u182a\u1820\u180b", "\u1820\u182a\u1821\u180b",
                "\u1820\u182b\u1820\u180b", "\u1820\u182c\u1821\u180b",
                "\u1820\u182d\u1821\u180b", "\u1820\u183a\u1820\u180b",
                "\u1820\u1839\u1820\u180b", "\u1820\u180b", "\u1821\u180b"
        }) {
            String z = from12ToZ52(w);
            assertFalse(z.contains("\u180b"), "Should not leak FVS1 for " + w + ": " + z);
        }
    }

    @Test
    void testV12NeutralWordFinalGAndReverse() {
        // ᠪᠢᠴᠢᠭ -> ᡳᡬᢚᡬᡬᡨ (neutral i-only word ending in g -> feminine g_32 in v1.2.0)
        assertEquals("\u1873\u186c\u189a\u186c\u186c\u1868", from12ToZ52("\u182a\u1822\u1834\u1822\u182d"));
        // ᠪᠢᠴᠢᠭ ᠦ᠋ᠨ -> ᡳᡬᢚᡬᡬᡨ ᡭᡧ
        assertEquals("\u1873\u186c\u189a\u186c\u186c\u1868 \u186d\u1867",
                from12ToZ52("\u182a\u1822\u1834\u1822\u182d\u202f\u1826\u180b\u1828"));
        // Masculine word ending in g (ᠵᠠᠷᠯᠢᠭ) stays masculine g_30 (\u1887)
        assertEquals("\u186c\u186a\u189e\u1891\u186c\u1887", from12ToZ52("\u1835\u1820\u1837\u182f\u1822\u182d"));
        // Delehi 1.1 unchanged for ᠪᠢᠴᠢᠭ
        assertEquals("\u1873\u186c\u189a\u186c\u1887", from11ToZ52("\u182a\u1822\u1834\u1822\u182d"));

        // Reverse: ᡳᢟᢘᡨ -> ᠪᠧᠲ᠋ᠠ᠋ (attached a+FVS1, no MVS \u180e)
        String zvBeta = new LetterFromTranslator(from12).translate("\u182a\u1827\u1832\u180b\u1820\u180b");
        String revBeta = new LetterToTranslator(to12).translate(zvBeta);
        assertEquals("\u182a\u1827\u1832\u180b\u1820\u180b", revBeta);

        // NNBSP + i + FVS1 + MVS + e: ᠪᠣᠯᠤᠨᠠᠮ ᠢ᠋᠎ᠡ -> ᡴᡭᢑᡭᡱᡪᢍ ᡫᡨ
        assertEquals("\u1874\u186d\u1891\u186d\u1871\u186a\u188d \u186b\u1868",
                from12ToZ52("\u182a\u1823\u182f\u1824\u1828\u1820\u182e\u202f\u1822\u180b\u180e\u1821"));
        // Reverse standalone crownless i (\ue00e) -> \u1822\u180b (i_01), crowned (\ue000\ue00e) -> \u1822 (i_00)
        assertEquals("\u1822\u180b", new LetterToTranslator(to12).translate("\ue00e"));
        assertEquals("\u1822", new LetterToTranslator(to12).translate("\ue000\ue00e"));

        // Mixed-harmony loanword ending in g: ᠲᠠᠢᠽᠥ᠋ᠡᠭ (a ... oe + e + g) -> feminine g_32 (ᢘᡪᡬᡬᢧᡭᡬᡪᡬᡨ)
        assertEquals("\u1898\u186a\u186c\u186c\u18a7\u186d\u186c\u186a\u186c\u1868",
                from12ToZ52("\u1832\u1820\u1822\u183d\u1825\u180b\u1821\u182d"));
        // Opposite mixed-harmony: ᠪᠡᠠᠭ (e + a + g) -> masculine g_30 (ᡳᡪᡪᢇ)
        assertEquals("\u1873\u186a\u186a\u1887", from12ToZ52("\u182a\u1821\u1820\u182d"));

        // Trailing / dangling MVS (U+180E) renders invisible and ends joining run
        assertEquals(from12ToZ52("\u182e\u1821\u1837\u182d\u1821\u1833"),
                from12ToZ52("\u182e\u1821\u1837\u182d\u1821\u1833\u180e")); // ᠮᠡᠷᠭᠡᠳ᠎ -> ᢌᡪᢞᢊᡪᡭᡧ
        assertEquals("\u188c\u186a\u189e\u188a\u186a\u186d\u1867",
                from12ToZ52("\u182e\u1821\u1837\u182d\u1821\u1833\u180e"));
        assertEquals(from12ToZ52("\u182d\u1820\u1837"), from12ToZ52("\u182d\u1820\u1837\u180e")); // ᠭᠠᠷ᠎
        assertEquals(from12ToZ52("\u1824\u182f\u1824\u1830"), from12ToZ52("\u1824\u182f\u1824\u1830\u180e")); // ᠤᠯᠤᠰ᠎
        assertEquals(from12ToZ52("\u1828\u1822\u1833\u1826\u1828"), from12ToZ52("\u1828\u1822\u1833\u1826\u1828\u180e")); // ᠨᠢᠳᠦᠨ᠎
        assertEquals(from12ToZ52("\u1820\u1834\u1820"), from12ToZ52("\u180e\u1820\u1834\u1820")); // ᠎ᠠᠴᠠ -> ᠠᠴᠠ
        // Valid MVS (X + MVS + a/e) still works
        assertEquals("\u1878\u186a\u1870\u1868", from12ToZ52("\u182c\u1820\u1828\u180e\u1820")); // ᠬᠠᠨ᠎ᠠ
        assertEquals("\u1865\u186a\u188d\u1868", from12ToZ52("\u1820\u182e\u180e\u1820")); // ᠠᠮ᠎ᠠ

        // Standalone uu / ueue question-particle ligatures in v1.2.0 (uu_00 / ueue_00 -> ᡭᡳ)
        assertEquals("\u186d\u1873", from12ToZ52("\u1824\u1824")); // ᠤᠤ -> ᡭᡳ
        assertEquals("\u186d\u1873", from12ToZ52("\u1826\u1826")); // ᠦᠦ -> ᡭᡳ
        assertEquals("\u1865\u186d\u1873", from12ToZ52("\u1823\u1823")); // ᠣᠣ -> ᡥᡭᡳ (unchanged)
        assertEquals("\u1865\u186d\u186c\u1873", from12ToZ52("\u1825\u1825")); // ᠥᠥ -> ᡥᡭᡬᡳ (unchanged)
        assertEquals("\u1865\u186d\u186d\u1890", from12ToZ52("\u1824\u1824\u182f")); // ᠤᠤᠯ (3+ letters unchanged)
        assertEquals("\u1865\u186d\u186c\u186d\u1890", from12ToZ52("\u1826\u1826\u182f")); // ᠦᠦᠯ (3+ letters unchanged)
        // Reverse ᡭᡳ (\ue001\ue011) -> \u202f\u1824\u1824
        assertEquals("\u202f\u1824\u1824", new LetterToTranslator(to12).translate("\ue001\ue011"));

        // Double i (1822+1822) renders as two single i_20 (ᡬᡬ), NOT triple shelb (ᡬᡬᡬ)
        assertEquals("\u1894\u186c\u186c\u186d\u186a\u189a\u186b",
                from12ToZ52("\u1830\u1822\u1822\u1833\u1834\u1822")); // ᠰᠢᠢᠳᠴᠢ -> ᢔᡬᡬᡭᡪᢚᡫ
        assertEquals("\u1865\u186d\u186c\u1891\u186c\u186c\u1867",
                from12ToZ52("\u1825\u182f\u1822\u1822\u1828")); // ᠥᠯᠢᠢᠨ -> ᡥᡭᡬᢑᡬᡬᡧ
        // NNBSP + y before non-i vowels uses hooked y_10 (ᢜ), while NNBSP + yi/yin keeps hookless y_11 (ᡬ)
        assertEquals("\u1874\u186d\u1891\u186a\u186a\u1873 \u189c\u186d\u188d",
                from12ToZ52("\u182a\u1823\u182f\u182c\u1824\u202f\u1836\u1824\u182e")); // ᠪᠣᠯᠬᠤ ᠶᠤᠮ -> ᡴᡭᢑᡪᡪᡳ ᢜᡭᢍ
        assertEquals("\u186c\u186a\u188e\u186a\u186a\u186a\u189e\u186a\u186a\u186a\u1894\u186a\u1867 \u189c\u186d\u188d",
                from12ToZ52("\u1835\u1820\u182e\u182c\u1820\u1837\u1820\u182d\u1830\u1820\u1828\u202f\u1836\u1824\u182e")); // ᠵᠠᠮᠬᠠᠷᠠᠭᠰᠠᠨ ᠶᠤᠮ
        assertEquals("\u1865\u1867 \u186c\u186c\u1867",
                from12ToZ52("\u1820\u202f\u1836\u1822\u1828")); // ᠠ ᠶᠢᠨ -> ᡥᡧ ᡬᡬᡧ (unchanged)
        assertEquals("\u1865\u1867 \u186c\u186b",
                from12ToZ52("\u1820\u202f\u1836\u1822")); // ᠠ ᠶᠢ -> ᡥᡧ ᡬᡫ (unchanged)
    }

    @Test
    void testToDelehi12AndRoundTrip() {
        String[] samples = {
                "\u182c\u1826\u180c",                             // ᠬᠦ᠌
                "\u182f\u1824\u180c",                             // ᠯᠤ᠌
                "\u1820\u1831\u180c\u1822",                       // ᠠᠱ᠌ᠢ
                "\u1821\u182d\u1826\u1828\u202f\u1833\u180b\u1826\u180d", // ᠡᠭᠦᠨ ᠳ᠋ᠦ᠍
                "\u182d\u1821\u1837\u202f\u1832\u1826\u180d",     // ᠭᠡᠷ ᠲᠦ᠍
        };
        for (String src : samples) {
            String zv = new LetterFromTranslator(from12).translate(src);
            String back = new LetterToTranslator(to12).translate(zv);
            String rtZv = new LetterFromTranslator(from12).translate(back);
            String z52Orig = new ShapeTranslator(toZ52).translate(zv);
            String z52Rt = new ShapeTranslator(toZ52).translate(rtZv);
            assertEquals(z52Orig, z52Rt, "Round-trip Z52 mismatch for " + src + " -> back=" + back);
        }
    }
}
