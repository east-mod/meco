package com.zvvnmod.meco.translate.letter.from.delehi12;

import com.zvvnmod.meco.translate.letter.from.delehi.FromDelehiCodeMapper;
import com.zvvnmod.meco.translate.word.CodeMapper;

import java.util.Map;

/**
 * Code mapper for Mongolian White (Delehi / Almas) Version 1.2.0 (2016.11.07).
 * Built on a fresh copy of Delehi 1.1 mappings without mutating FromDelehiCodeMapper,
 * overriding and adding all GSUB / FVS / MVS / NNBSP differences in v1.2.0.
 */
public class FromDelehi12CodeMapper {
    public static CodeMapper mapper;
    public static CodeMapper chaghMapper;
    public static CodeMapper hundiiMapper;
    public static CodeMapper saarmag;
    public static char[] doubleIEhishig = {'\u1820', '\u1821', '\u1823', '\u1824', '\u1827'};

    static {
        chaghMapper = copyOf(FromDelehiCodeMapper.chaghMapper);
        hundiiMapper = copyOf(FromDelehiCodeMapper.hundiiMapper);
        saarmag = copyOf(FromDelehiCodeMapper.saarmag);
        mapper = copyOf(FromDelehiCodeMapper.mapper);

        applyV12Overrides();
    }

    private static CodeMapper copyOf(CodeMapper src) {
        CodeMapper dst = new CodeMapper(Math.max(32, src.map.size() * 2));
        dst.map.putAll(src.map);
        return dst;
    }

    private static void applyV12Overrides() {
        Map<String, String> m = mapper.map;

        // ------------------------------------------------------------------
        // 1. Vowels a/e/i/o/u/oe/ue FVS1/FVS2/FVS3 rules in v1.2.0
        // ------------------------------------------------------------------
        // a (1820) & e (1821)
        m.put("\u0020\u1820\u180b\u0020", "\ue000\ue00d"); // a_01
        m.put("\u0020\u1821\u180b\u0020", "\ue00d");       // e_01
        m.put("\u0020\u1820\u180c\u0020", "\ue00d");       // a_02
        m.put("\u0020\u1820\u180d\u0020", "\ue000\ue00c"); // a_03
        m.put("\u1820\u180b\u0020", "\ue00d");             // a_31 (left-turning tail)
        m.put("\u1821\u180b\u0020", "\ue00d");             // e_31 (left-turning tail)
        m.put("\u1820\u180c\u0020", "\ue00c");             // a_32
        m.put("\u1821\u180c\u0020", "\ue00c");             // e_32
        m.put("\u1820\u180b", "\ue005\ue005");             // a_21 (double tooth)
        m.put("\u1820\u180c", "\ue005");
        m.put("\u1821\u180c", "\ue005");
        m.put("\u1821\u180b", "\ue005");

        // i (1822)
        m.put("\u0020\u1822\u180c\u0020", "\ue01a");       // i_02
        m.put("\u0020\u1822\u180d\u0020", "\ue000\ue00e"); // i_03
        m.put("\u0020\u202f\u1822\u180c\u0020", "\u0020\ue01a");
        m.put("\u0020\u202f\u1822\u180d\u0020", "\u0020\ue000\ue00e");
        m.put("\u1822\u180b\u0020", "\ue00e");
        m.put("\u1822\u180b", "\ue006");
        m.put("\u1822\u180d", "\ue006");                   // i_23: single shelb even after vowel

        // o/u/oe/ue (1823..1826) isolated & final FVS1/FVS2/FVS3
        m.put("\u0020\u1823\u180b\u0020", "\ue000\ue00f"); // o_00 (no o_01 in v1.2)
        m.put("\u0020\u1824\u180c\u0020", "\ue01b");       // u_02
        m.put("\u0020\u1824\u180d\u0020", "\ue000\ue008"); // u_03
        m.put("\u0020\u1825\u180b\u0020", "\ue000\ue011"); // oe_01
        m.put("\u0020\u1826\u180c\u0020", "\ue01b");       // ue_02
        m.put("\u0020\u1826\u180d\u0020", "\ue01b");       // ue_03
        m.put("\u0020\u202f\u1823\u180b\u0020", "\u0020\ue000\ue00f");
        m.put("\u0020\u202f\u1824\u180d\u0020", "\u0020\ue000\ue008");
        m.put("\u0020\u202f\u1825\u180b\u0020", "\u0020\ue000\ue011");
        m.put("\u0020\u202f\u1826\u180d\u0020", "\u0020\ue01b");

        // Final o/u/oe/ue + FVS2/FVS3 in non-first-syllable positions
        m.put("\u1823\u180c", "\ue008");
        m.put("\u1824\u180c", "\ue008");
        m.put("\u1823\u180c\u0020", "\ue011");             // o_32: round belly
        m.put("\u1824\u180c\u0020", "\ue011");             // u_32: round belly
        m.put("\u1823\u180c\u180e", "\ue011");
        m.put("\u1824\u180c\u180e", "\ue011");
        m.put("\u1823\u180c\u180e\u1820\u0020", "\ue011\ue00d");
        m.put("\u1824\u180c\u180e\u1820\u0020", "\ue011\ue00d");
        m.put("\u1823\u180c\u180e\u1821\u0020", "\ue011\ue00d");
        m.put("\u1824\u180c\u180e\u1821\u0020", "\ue011\ue00d");
        m.put("\u1825\u180c\u0020", "\ue00f");             // oe_32: belly with tail, no shelb
        m.put("\u1826\u180c\u0020", "\ue00f");             // ue_32: belly with tail, no shelb
        m.put("\u1825\u180d\u0020", "\ue011");             // oe_33: round belly
        m.put("\u1826\u180d\u0020", "\ue011");             // ue_33: round belly

        // Medial/initial d / d+180B + i/o/u/oe/ue + FVS2/FVS3
        m.put("\u0020\u1833\u1822\u180d", "\ue042\ue006");
        m.put("\u0020\u1833\u180b\u1822\u180d", "\ue045\ue006");
        for (String dPrefix : new String[]{"\u1833", "\u1833\u180b"}) {
            m.put(dPrefix + "\u1822\u180d", "\ue046\ue006");
            for (String v : new String[]{"\u1823", "\u1824"}) {
                m.put(dPrefix + v + "\u180c\u0020", "\ue046\ue011");
                m.put(dPrefix + v + "\u180b\u0020", "\ue046\ue00f");
            }
            for (String v : new String[]{"\u1825", "\u1826"}) {
                m.put(dPrefix + v + "\u180c\u0020", "\ue046\ue00f");
                m.put(dPrefix + v + "\u180d\u0020", "\ue046\ue011");
                m.put(dPrefix + v + "\u180b\u0020", "\ue046\ue010");
            }
        }
        // Medial h/g + o/u + FVS2 (round belly)
        for (String v : new String[]{"\u1823", "\u1824"}) {
            m.put("\u182c" + v + "\u180c\u0020", "\ue005\ue005\ue011");
            m.put("\u182d" + v + "\u180c\u0020", "\ue028\ue028\ue011");
            m.put("\u1830\u182d" + v + "\u180c\u0020", "\ue03d\ue005\ue005\ue011");
            m.put("\u1833\u182d" + v + "\u180c\u0020", "\ue008\ue005\ue005\ue005\ue011");
        }
        // Medial n + i + FVS3
        m.put("\u1828\u1822\u180d", "\ue028\ue006");

        // Medial oe/ue + FVS3 (ue_23 = belly without shelb)
        m.put("\u1825\u180d", "\ue008");
        m.put("\u1826\u180d", "\ue008");

        // ------------------------------------------------------------------
        // 2. L42: Initial non-bowed consonant + final o/u/oe/ue
        //    In v1.2.0: bare o/u -> tail (\ue00f), bare oe/ue -> shelb+tail (\ue010),
        //    o/u+180C -> round (\ue011), oe/ue+180C -> tail (\ue00f), oe/ue+180D -> round (\ue011)
        // ------------------------------------------------------------------
        String[][] initConsonants = {
                {"\u1828", "\ue027"},       // n
                {"\u1828\u180b", "\ue000"}, // n+fvs1
                {"\u1829", "\ue005\ue031"}, // ng
                {"\u182c", "\ue02f"},       // h (masc before o/u)
                {"\u182d", "\ue034"},       // g (masc before o/u)
                {"\u182e", "\ue036"},       // m
                {"\u182f", "\ue039"},       // l
                {"\u1830", "\ue03c"},       // s
                {"\u1831", "\ue03f"},       // sh
                {"\u1831\u180b", "\ue03c"}, // sh+fvs1
                {"\u1831\u180c", "\ue03f"}, // sh+fvs2
                {"\u1832", "\ue042"},       // t
                {"\u1833", "\ue045"},       // d (L41: d_10 -> d_11 before final vowel)
                {"\u1833\u180b", "\ue045"}, // d+fvs1
                {"\u1833\u180c", "\ue042"}, // d+fvs2 (forces d_12 = t-like)
                {"\u1834", "\ue04a"},       // ch
                {"\u1835", "\ue04d"},       // j
                {"\u1836", "\ue050"},       // y
                {"\u1836\u180b", "\ue04d"}, // y+fvs1
                {"\u1836\u180c", "\ue050"}, // y+fvs2
                {"\u1837", "\ue053"},       // r
                {"\u1838", "\ue056"},       // w
                {"\u183c", "\ue05f"},       // ts
                {"\u183d", "\ue062"},       // z
                {"\u183e", "\ue000\ue066"}, // hh
                {"\u183f", "\ue068"},       // rh
        };
        for (String[] pair : initConsonants) {
            String c = pair[0];
            String zv = pair[1];
            // Ensure prefix keys exist for greedy matching
            if (!m.containsKey("\u0020" + c)) {
                m.put("\u0020" + c, zv);
            }
            // o/u (1823, 1824)
            for (String v : new String[]{"\u1823", "\u1824"}) {
                if (!m.containsKey("\u0020" + c + v)) {
                    m.put("\u0020" + c + v, zv + "\ue008");
                }
                m.put("\u0020" + c + v + "\u0020", zv + "\ue00f");         // L42: o_31/u_31
                m.put("\u0020" + c + v + "\u180b\u0020", zv + "\ue00f");   // o_31/u_31
                m.put("\u0020" + c + v + "\u180c\u0020", zv + "\ue011");   // o_32/u_32 (round belly)
            }
            // oe/ue (1825, 1826) — skip h/g here because h/g + oe/ue use bowed ligatures
            if (!c.equals("\u182c") && !c.equals("\u182d")) {
                for (String v : new String[]{"\u1825", "\u1826"}) {
                    if (!m.containsKey("\u0020" + c + v)) {
                        m.put("\u0020" + c + v, zv + "\ue008\ue006");
                    }
                    m.put("\u0020" + c + v + "\u180d", zv + "\ue008");         // ue_23: no shelb
                    m.put("\u0020" + c + v + "\u0020", zv + "\ue010");         // L42: oe_31/ue_31
                    m.put("\u0020" + c + v + "\u180b\u0020", zv + "\ue010");   // oe_31/ue_31
                    m.put("\u0020" + c + v + "\u180c\u0020", zv + "\ue00f");   // oe_32/ue_32
                    m.put("\u0020" + c + v + "\u180d\u0020", zv + "\ue011");   // oe_33/ue_33 (round belly)
                }
            }
        }

        // ------------------------------------------------------------------
        // 3. Bowed consonants (b, p, h, g, f, k, kh) + oe/ue/o/u/a/e/i in v1.2.0
        //    In v1.2.0: 2-letter C+oe/ue -> WITH shelb (boe_01/hue_01),
        //    C+oe/ue+180C -> NO shelb (boe_00/hue_00), C+oe/ue+180D -> C_10 + oe_33,
        //    medial C+oe/ue+180D -> boe_11 (no shelb).
        // ------------------------------------------------------------------
        // [char, initC, isolWithShelb, isolNoShelb, initWithShelb, initNoShelb, tailNoShelb, tailWithShelb]
        String[][] bowed = {
                {"\u182a", "\ue029", "\ue07b", "\ue084", "\ue082\ue006", "\ue082", "\ue084", "\ue0cd"}, // b
                {"\u182b", "\ue02c", "\ue088", "\ue091", "\ue08f\ue006", "\ue08f", "\ue091", "\ue0ce"}, // p
                {"\u182c", "\ue030", "\ue093", "\ue09c", "\ue09a",       "\ue09a", "\ue09c", "\ue0cf"}, // h (fem)
                {"\u182d", "\ue030", "\ue093", "\ue09c", "\ue09a",       "\ue09a", "\ue09c", "\ue0cf"}, // g (fem)
                {"\u1839", "\ue059", "\ue0a1", "\ue0aa", "\ue0a8\ue006", "\ue0a8", "\ue0aa", "\ue0d0"}, // f
                {"\u183a", "\ue05c", "\ue0af", "\ue0ae", "\ue0b9\ue006", "\ue0b9", "\ue0bc", "\ue0af"}, // k
                {"\u183b", "\ue05c", "\ue0af", "\ue0ae", "\ue0b9\ue006", "\ue0b9", "\ue0bc", "\ue0af"}, // kh
        };
        for (String[] b : bowed) {
            String c = b[0], initC = b[1], isolShelb = b[2], isolNoShelb = b[3],
                    initShelb = b[4], initNoShelb = b[5], tailNoShelb = b[6], tailShelb = b[7];
            for (String v : new String[]{"\u1825", "\u1826"}) {
                // 2-letter word C+oe/ue
                m.put("\u0020" + c + v + "\u0020", isolShelb);
                m.put("\u0020" + c + v + "\u180b\u0020", isolShelb);
                m.put("\u0020" + c + v + "\u180c\u0020", isolNoShelb);
                m.put("\u0020" + c + v + "\u180d\u0020", initC + "\ue011");
                // initial C+oe/ue + FVS1/FVS3
                m.put("\u0020" + c + v + "\u180b", initShelb);
                m.put("\u0020" + c + v + "\u180d", initNoShelb);
                // non-initial final C+oe/ue + FVS1/FVS2/FVS3
                m.put(c + v + "\u180b\u0020", tailShelb);
                m.put(c + v + "\u180c\u0020", tailNoShelb);
                m.put(c + v + "\u180d\u0020", tailNoShelb);
            }
            // b/p/f/k/kh + o/u + FVS2 (180C) -> unligated round belly
            if (!c.equals("\u182c") && !c.equals("\u182d")) {
                for (String v : new String[]{"\u1823", "\u1824"}) {
                    m.put("\u0020" + c + v + "\u180c\u0020", initC + "\ue011");
                }
            }
        }
        // Bowed consonants + final a/e + FVS1 (180B) in v1.2.0
        m.put("\u0020\u182a\u1820\u180b\u0020", "\ue07c\ue00d"); // ba_00
        m.put("\u0020\u182a\u1821\u180b\u0020", "\ue07c\ue00d"); // be_00
        m.put("\u182a\u1820\u180b\u0020", "\ue07d\ue00d");       // ba_30
        m.put("\u182a\u1821\u180b\u0020", "\ue07d\ue00d");       // be_30
        m.put("\u0020\u182a\u1821\u180b", "\ue029\ue005");       // b_10 + e_21
        m.put("\u0020\u182a\u1822\u180d", "\ue07f");             // bi_10
        m.put("\u0020\u182b\u1820\u180b\u0020", "\ue089\ue00d"); // pa_00
        m.put("\u0020\u182b\u1821\u180b\u0020", "\ue089\ue00d"); // pe_00
        m.put("\u182b\u1820\u180b\u0020", "\ue08a\ue00d");       // pa_30
        m.put("\u182b\u1821\u180b\u0020", "\ue08a\ue00d");       // pe_30
        m.put("\u0020\u182c\u1821\u180b\u0020", "\ue094\ue00d"); // he_00
        m.put("\u182c\u1821\u180b\u0020", "\ue095\ue00d");       // he_30
        m.put("\u0020\u182d\u1821\u180b\u0020", "\ue094\ue00d"); // ge_00
        m.put("\u182d\u1821\u180b\u0020", "\ue095\ue00d");       // ge_30
        m.put("\u1830\u182d\u1821\u180b\u0020", "\ue03d\ue095\ue00d");
        m.put("\u1833\u182d\u1821\u180b\u0020", "\ue008\ue005\ue095\ue00d");
        m.put("\u0020\u1839\u1820\u180b\u0020", "\ue0a2\ue00d"); // fa_00
        m.put("\u0020\u1839\u1821\u180b\u0020", "\ue0a2\ue00d"); // fe_00
        m.put("\u1839\u1820\u180b\u0020", "\ue0a3\ue00d");       // fa_30
        m.put("\u1839\u1821\u180b\u0020", "\ue0a3\ue00d");       // fe_30
        m.put("\u0020\u183a\u1820\u180b\u0020", "\ue0b0\ue00d"); // ka_00
        m.put("\u0020\u183a\u1821\u180b\u0020", "\ue0b0\ue00d"); // ke_00
        m.put("\u183a\u1820\u180b\u0020", "\ue0b1\ue00d");       // ka_30
        m.put("\u183a\u1821\u180b\u0020", "\ue0b1\ue00d");       // ke_30
        m.put("\u0020\u183b\u1820\u180b\u0020", "\ue0b0\ue00d"); // kha_00
        m.put("\u0020\u183b\u1821\u180b\u0020", "\ue0b0\ue00d"); // khe_00
        m.put("\u183b\u1820\u180b\u0020", "\ue0b1\ue00d");       // kha_30
        m.put("\u183b\u1821\u180b\u0020", "\ue0b1\ue00d");       // khe_30

        // ------------------------------------------------------------------
        // 4. L41: Initial d (1833) before word-final vowel -> d_11 (\ue045)
        // ------------------------------------------------------------------
        m.put("\u0020\u1833\u1820\u0020", "\ue045\ue00c");
        m.put("\u0020\u1833\u1821\u0020", "\ue045\ue00c");
        m.put("\u0020\u1833\u1822\u0020", "\ue045\ue00e");
        // d + FVS1/FVS2 isolated & medial
        m.put("\u0020\u1833\u180b\u0020", "\ue042"); // d_01
        m.put("\u0020\u1833\u180c", "\ue042");       // d_12
        m.put("\u1833\u180c", "\ue008\ue005");       // d_22

        // ------------------------------------------------------------------
        // 5. L36 & L43: sh (1831) before i (1822) drops dots, except 2-letter "shi"
        //    sh+FVS1 (180B) = undotted s; sh+FVS2 (180C) = forced dotted sh
        // ------------------------------------------------------------------
        m.put("\u0020\u1831\u1822\u0020", "\ue03f\ue00e");       // L43: 2-letter shi stays dotted
        m.put("\u0020\u1831\u1822", "\ue03c\ue006");             // L36: initial shi... drops dots
        m.put("\u1831\u1822", "\ue03d\ue006");                   // L36: medial shi drops dots
        m.put("\u1831\u1822\u0020", "\ue03d\ue00e");             // L36: final shi drops dots
        m.put("\u0020\u1831\u180b\u0020", "\ue03c");             // sh_01
        m.put("\u0020\u1831\u180b", "\ue03c");                   // sh_11
        m.put("\u1831\u180b", "\ue03d");                         // sh_21
        m.put("\u0020\u1831\u180c", "\ue03f");                   // sh_12 (forced dotted)
        m.put("\u0020\u1831\u180c\u1822", "\ue03f\ue006");
        m.put("\u0020\u1831\u180c\u1822\u0020", "\ue03f\ue00e");
        m.put("\u1831\u180c", "\ue040");                         // sh_22 (forced dotted)
        m.put("\u1831\u180c\u1822", "\ue040\ue006");
        m.put("\u1831\u180c\u1822\u0020", "\ue040\ue00e");

        // ------------------------------------------------------------------
        // 6. h (182C) & g (182D) FVS1/FVS2/FVS3 in v1.2.0
        //    h: FVS1=dotted g, FVS2=fem h, FVS3=masc h
        //    g: FVS1=masc h (init)/dotted g (medi)/masc g (fina), FVS2=fem g, FVS3=masc g (init)/undotted (medi)/dotted (fina)
        // ------------------------------------------------------------------
        // h (182C)
        m.put("\u0020\u182c\u180b\u0020", "\ue034");
        m.put("\u0020\u182c\u180b", "\ue034");
        m.put("\u182c\u180b", "\ue028\ue028");
        m.put("\u182c\u180b\u0020", "\ue032");
        m.put("\u0020\u182c\u180c\u0020", "\ue030");
        m.put("\u0020\u182c\u180c", "\ue030");
        m.put("\u182c\u180c", "\ue031");
        m.put("\u182c\u180c\u0020", "\ue006\ue00d");
        m.put("\u0020\u182c\u180d\u0020", "\ue02f");
        m.put("\u0020\u182c\u180d", "\ue02f");
        m.put("\u182c\u180d", "\ue005\ue005");
        m.put("\u182c\u180d\u0020", "\ue032");
        // h+180C followed by e/i/oe/ue still ligates to fem h
        m.put("\u0020\u182c\u180c\u1821\u0020", "\ue094\ue00d");
        m.put("\u0020\u182c\u180c\u1821", "\ue094");
        m.put("\u182c\u180c\u1821", "\ue095");
        m.put("\u182c\u180c\u1821\u0020", "\ue095\ue00d");
        m.put("\u0020\u182c\u180c\u1822\u0020", "\ue092");
        m.put("\u0020\u182c\u180c\u1822", "\ue097");
        m.put("\u182c\u180c\u1822", "\ue098");
        m.put("\u182c\u180c\u1822\u0020", "\ue099");
        // h+180B before e (L34: e_30 -> e_31)
        m.put("\u0020\u182c\u180b\u1821\u0020", "\ue034\ue00d");
        m.put("\u182c\u180b\u1821\u0020", "\ue028\ue028\ue00d");

        // Neutral-vowel (SAARMAG, i-only) words ending in g (182D) render feminine g_32 (\ue006\ue00d) in v1.2.0
        saarmag.map.put("\u182d\u0020", "\ue006\ue00d");

        // g (182D)
        m.put("\u0020\u182d\u180b\u0020", "\ue02f");
        m.put("\u0020\u182d\u180b", "\ue02f");
        m.put("\u182d\u180b", "\ue028\ue028");
        m.put("\u182d\u180b\u0020", "\ue032");
        m.put("\u0020\u182d\u180c\u0020", "\ue030");
        m.put("\u0020\u182d\u180c", "\ue030");
        m.put("\u182d\u180c", "\ue031");
        m.put("\u182d\u180c\u0020", "\ue006\ue00d");
        m.put("\u0020\u182d\u180d\u0020", "\ue034");
        m.put("\u0020\u182d\u180d", "\ue034");
        m.put("\u182d\u180d", "\ue005\ue005");
        m.put("\u182d\u180d\u0020", "\ue032");
        // g+180C followed by e/i
        m.put("\u0020\u182d\u180c\u1821\u0020", "\ue094\ue00d");
        m.put("\u0020\u182d\u180c\u1821", "\ue094");
        m.put("\u182d\u180c\u1821", "\ue095");
        m.put("\u182d\u180c\u1821\u0020", "\ue095\ue00d");
        m.put("\u0020\u182d\u180c\u1822\u0020", "\ue092");
        m.put("\u0020\u182d\u180c\u1822", "\ue097");
        m.put("\u182d\u180c\u1822", "\ue098");
        m.put("\u182d\u180c\u1822\u0020", "\ue099");
        // g+180B before e (L34)
        m.put("\u0020\u182d\u180b\u1821\u0020", "\ue02f\ue00d");
        m.put("\u182d\u180b\u1821\u0020", "\ue028\ue028\ue00d");

        // ------------------------------------------------------------------
        // 7. Other consonant FVS / MVS additions in v1.2.0
        // ------------------------------------------------------------------
        // n (1828)
        m.put("\u1828\u180c", "\ue005");             // n_22
        m.put("\u1828\u180c\u0020", "\ue00c");       // n_32
        // j (1835) before MVS (L24) & FVS1
        m.put("\u1835\u180b\u0020", "\ue00e");       // y_30
        m.put("\u1835\u180e", "\ue04e");
        m.put("\u1835\u180e\u1820\u0020", "\ue00e\ue00d");
        m.put("\u1835\u180e\u1821\u0020", "\ue00e\ue00d");
        // y (1836)
        m.put("\u1836\u180c", "\ue006\ue006");       // y_22: double shelb
        m.put("\u0020\u1836\u180c", "\ue050");       // y_12
        // w (1838)
        m.put("\u1838\u180b", "\ue008");             // w_21
        m.put("\u1838\u180b\u0020", "\ue011");       // w_31
        // s (1830) & b (182A) final FVS
        m.put("\u1830\u180b\u0020", "\ue03e");
        m.put("\u1830\u180c\u0020", "\ue03e");
        m.put("\u182a\u180b\u0020", "\ue02b");
        // ee (1827) + FVS1
        m.put("\u0020\u1827\u180b\u0020", "\ue000\ue058");
        m.put("\u1827\u180b\u0020", "\ue058");
        // lh (1840), zhi (1841), chi (1842) — missing in v1.1
        m.put("\u0020\u1840\u0020", "\ue039\ue066");
        m.put("\u0020\u1840", "\ue039\ue066");
        m.put("\u1840", "\ue03a\ue066");
        m.put("\u1840\u0020", "\ue03a\ue067");
        m.put("\u0020\u1841\u0020", "\ue066");
        m.put("\u0020\u1841", "\ue066");
        m.put("\u1841", "\ue066");
        m.put("\u1841\u0020", "\ue067");
        m.put("\u0020\u1842\u0020", "\ue04a");
        m.put("\u0020\u1842", "\ue04a");
        m.put("\u1842", "\ue04b");
        m.put("\u1842\u0020", "\ue04c");

        // ------------------------------------------------------------------
        // 8. NNBSP (\u202F) suffix rules in v1.2.0 (L08..L17, L38, L39)
        //    Every intermediate prefix is registered so LetterFromTranslator's
        //    greedy prefix matcher can reach the full suffix key!
        // ------------------------------------------------------------------
        // L13: NNBSP + chu / chue -> round belly (\ue011)
        m.put("\u0020\u202f\u1834", "\u0020\ue04a");
        m.put("\u0020\u202f\u1834\u1824\u0020", "\u0020\ue04a\ue011");
        m.put("\u0020\u202f\u1834\u1826\u0020", "\u0020\ue04a\ue011");

        // L14: NNBSP + hue -> hue_00 (\ue09c, no shelb)
        m.put("\u0020\u202f\u182c", "\u0020\ue02f");
        m.put("\u0020\u202f\u182c\u1826\u0020", "\u0020\ue09c");

        // L16 & L39: NNBSP + d / d+FVS1 / t + u / ue / ue+FVS3 / uer / ueni / ueger
        // d+FVS1 + u/ue/ue+FVS3
        m.put("\u0020\u202f\u1833\u180b\u1824", "\u0020\ue045\ue008");
        m.put("\u0020\u202f\u1833\u180b\u1824\u0020", "\u0020\ue045\ue00f");       // L42 fires on d_11
        m.put("\u0020\u202f\u1833\u180b\u1824\u180c\u0020", "\u0020\ue045\ue011"); // u_32
        m.put("\u0020\u202f\u1833\u180b\u1826", "\u0020\ue045\ue008\ue006");
        m.put("\u0020\u202f\u1833\u180b\u1826\u0020", "\u0020\ue045\ue010");       // L42 fires on d_11
        m.put("\u0020\u202f\u1833\u180b\u1826\u180c\u0020", "\u0020\ue045\ue00f"); // ue_32
        m.put("\u0020\u202f\u1833\u180b\u1826\u180d", "\u0020\ue045\ue008");       // ue_23 (e.g. d1ue3ni)
        m.put("\u0020\u202f\u1833\u180b\u1826\u180d\u0020", "\u0020\ue045\ue011"); // ue_33 (round belly!)

        // NNBSP + d (bare) + u/ue/uer/ueni/uegar (L16: d_10 -> d_11.1, L39: no shelb)
        m.put("\u0020\u202f\u1833\u1824", "\u0020\ue045\ue008");
        m.put("\u0020\u202f\u1833\u1824\u0020", "\u0020\ue045\ue011");
        m.put("\u0020\u202f\u1833\u1826", "\u0020\ue045\ue008");
        m.put("\u0020\u202f\u1833\u1826\u0020", "\u0020\ue045\ue011");
        m.put("\u0020\u202f\u1833\u1826\u180d\u0020", "\u0020\ue045\ue011");

        // NNBSP + t + u/ue/ue+FVS3/uer/ueni (L16: t_10 -> t_10.1, L39: no shelb)
        m.put("\u0020\u202f\u1832", "\u0020\ue042");
        m.put("\u0020\u202f\u1832\u1824", "\u0020\ue042\ue008");
        m.put("\u0020\u202f\u1832\u1824\u0020", "\u0020\ue042\ue011");
        m.put("\u0020\u202f\u1832\u1824\u180c\u0020", "\u0020\ue042\ue011");
        m.put("\u0020\u202f\u1832\u1826", "\u0020\ue042\ue008");
        m.put("\u0020\u202f\u1832\u1826\u0020", "\u0020\ue042\ue011");
        m.put("\u0020\u202f\u1832\u1826\u180c\u0020", "\u0020\ue042\ue00f");
        m.put("\u0020\u202f\u1832\u1826\u180d", "\u0020\ue042\ue008");
        m.put("\u0020\u202f\u1832\u1826\u180d\u0020", "\u0020\ue042\ue011");

        // L39: NNBSP + d1uer, d1ueni, yuem, luege, nuegen (ue_21 -> ue_23: no shelb)
        m.put("\u0020\u202f\u1833\u180b\u1826\u1837\u0020", "\u0020\ue045\ue008\ue055");
        m.put("\u0020\u202f\u1833\u180b\u1826\u1828", "\u0020\ue045\ue008\ue028");
        m.put("\u0020\u202f\u1833\u180b\u1826\u1828\u1822\u0020", "\u0020\ue045\ue008\ue028\ue00e");
        m.put("\u0020\u202f\u1836\u1826", "\u0020\ue050\ue008");
        m.put("\u0020\u202f\u1836\u1826\u182e\u0020", "\u0020\ue050\ue008\ue038");
        m.put("\u0020\u202f\u182f", "\u0020\ue039");
        m.put("\u0020\u202f\u182f\u1826", "\u0020\ue039\ue008");
        m.put("\u0020\u202f\u1828", "\u0020\ue027");
        m.put("\u0020\u202f\u1828\u1826", "\u0020\ue027\ue008");

        // L17: NNBSP + y defaults to hooked y_10 (\ue050) for non-i vowels (e.g.  ᠶᠤᠮ -> ᢜᡭᢍ),
        // while NNBSP + yi / yin uses hookless y_11 (\ue04d)
        m.put("\u0020\u202f\u1836", "\u0020\ue050");
        m.put("\u0020\u202f\u1836\u1822", "\u0020\ue04d\ue006");
        m.put("\u0020\u202f\u1836\u1822\u0020", "\u0020\ue04d\ue00e");
        m.put("\u0020\u202f\u1836\u1822\u1828\u0020", "\u0020\ue04d\ue006\ue00c");

        // NNBSP + i + FVS1 + MVS + a/e (e.g. ᠪᠣᠯᠤᠨᠠᠮ ᠢ᠋᠎ᠡ -> ᡴᡭᢑᡭᡱᡪᢍ ᡫᡨ)
        m.put("\u0020\u202f\u1822\u180b\u180e", "\u0020\ue00e");
        m.put("\u0020\u202f\u1822\u180b\u180e\u1820\u0020", "\u0020\ue00e\ue00d");
        m.put("\u0020\u202f\u1822\u180b\u180e\u1821\u0020", "\u0020\ue00e\ue00d");

        // NNBSP + u/ue + FVS1 + n/d (common in hiimor: ᠤ᠋ᠨ, ᠦ᠋ᠨ, ᠤ᠋ᠳ, ᠦ᠋ᠳ)
        m.put("\u0020\u202f\u1824\u180b\u1828\u0020", "\u0020\ue001\ue00c");
        m.put("\u0020\u202f\u1826\u180b\u1828\u0020", "\u0020\ue001\ue00c");
        m.put("\u0020\u202f\u1824\u180b\u1833\u0020", "\u0020\ue001\ue008\ue00c");
        m.put("\u0020\u202f\u1826\u180b\u1833\u0020", "\u0020\ue001\ue008\ue00c");

        // Standalone uu / ueue question-particle ligatures in v1.2.0 (uu_00 / ueue_00 -> ᡭᡳ)
        m.put("\u0020\u1824\u1824\u0020", "\ue001\ue011");
        m.put("\u0020\u1826\u1826\u0020", "\ue001\ue011");

        // Dangling / standalone MVS (U+180E) renders as 0-width invisible uni180E.mvs_00 in v1.2.0
        // and acts as a joining break (handled in Delehi12TranslateRuleFrom).
        m.put("\u0020\u180e\u0020", "");
        m.put("\u0020\u180e", "");
        m.put("\u180e\u0020", "");
        m.put("\u180e", "");
        m.put("\u1828\u180e\u0020", "\ue00c");
        m.put("\u1828\u180e", "\ue00c");
        m.put("\u182e\u180e", "\ue038");
        m.put("\u182f\u180e", "\ue03b");
        m.put("\u1836\u180e", "\ue00e");
        m.put("\u1837\u180e", "\ue055");
        chaghMapper.map.put("\u182d\u180e\u0020", "\ue032");
        chaghMapper.map.put("\u182c\u180e", "\ue032");
        chaghMapper.map.put("\u182d\u180e", "\ue032");
        chaghMapper.map.put("\u1830\u182d\u180e", "\ue03d\ue032");
        chaghMapper.map.put("\u1833\u182d\u180e", "\ue008\ue005\ue032");
        hundiiMapper.map.put("\u182d\u180e\u0020", "\ue006\ue00d");
        hundiiMapper.map.put("\u182c\u180e", "\ue032");
        hundiiMapper.map.put("\u182d\u180e", "\ue006\ue00d");
        hundiiMapper.map.put("\u1830\u182d\u180e", "\ue03d\ue006\ue00d");
        hundiiMapper.map.put("\u1833\u182d\u180e", "\ue008\ue005\ue006\ue00d");
        saarmag.map.put("\u182d\u180e\u0020", "\ue006\ue00d");
        saarmag.map.put("\u182c\u180e", "\ue032");
        saarmag.map.put("\u182d\u180e", "\ue006\ue00d");
        saarmag.map.put("\u1830\u182d\u180e", "\ue03d\ue006\ue00d");
        saarmag.map.put("\u1833\u182d\u180e", "\ue008\ue005\ue006\ue00d");
    }
}
