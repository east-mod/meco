package com.zvvnmod.meco.translate.letter.to.delehi12;

import com.zvvnmod.meco.translate.letter.to.delehi.ToDelehiCodeMapper;
import com.zvvnmod.meco.translate.word.CodeMapper;

import java.util.Map;

/**
 * Code mapper from Zvvnmod to Mongolian White (Delehi / Almas) Version 1.2.0 (2016.11.07).
 * Built on a fresh copy of ToDelehiCodeMapper without mutating v1.1.
 */
public class ToDelehi12CodeMapper {
    public static CodeMapper mapper;

    static {
        mapper = new CodeMapper(Math.max(512, ToDelehiCodeMapper.mapper.map.size() * 2));
        mapper.map.putAll(ToDelehiCodeMapper.mapper.map);
        applyV12Overrides();
    }

    private static void applyV12Overrides() {
        Map<String, String> m = mapper.map;

        // Single medial i (shelb): in v1.2.0 FVS3 must follow \u1822 (\u1822\u180d -> i_23)
        m.put("\ue006", "\u1822\u180d");
        m.put("\ue005\ue006", "\u1820\u1822\u180d");

        // Isolated/initial u_01/u_11: in v1.2.0 \u1823 has no o_01, use \u1824\u180b (u_01/u_11)
        m.put("\ue001", "\u1824\u180b");
        m.put("\ue01b", "\u1824\u180b");

        // Final round belly o/u/oe/ue: \u1823\u180c -> o_32 (round belly in both 2-letter & longer words)
        m.put("\ue011", "\u1823\u180c");

        // h / g FVS shifts in v1.2.0:
        //   \ue030 (initial fem h/g) -> \u182c\u180c (h_12)
        //   \ue031 (medial fem h/g)  -> \u182c\u180c (h_22)
        //   \ue032 (final masc h/g)  -> \u182d\u180b (g_31)
        //   \ue006\ue00d (final fem) -> \u182c\u180c (h_32)
        m.put("\ue030", "\u182c\u180c");
        m.put("\ue031", "\u182c\u180c");
        m.put("\ue032", "\u182d\u180b");
        m.put("\ue006\ue00d", "\u182c\u180c");

        // sh (1831): use \u1831\u180c (sh_12/sh_22) so dots are preserved even before i (L36)
        m.put("\ue03f", "\u1831\u180c");
        m.put("\ue040", "\u1831\u180c");

        // Bowed consonant + final oe/ue WITHOUT shelb (\ue09c, \ue0bc):
        // in v1.2.0 bare C+1825 yields WITH-shelb (hoe_01/koe_01), so use C+1825+180c -> hoe_00/koe_00
        m.put("\ue09c", "\u182c\u1825\u180c");
        m.put("\ue0bc", "\u183a\u1825\u180c");

        // Attached final a+FVS1 (a_31) after medial t/d (\ue043/\ue046) instead of detached MVS (\u180e\u1820)
        m.put("\ue043\ue00d", "\u1832\u180b\u1820\u180b");
        m.put("\ue046\ue00d", "\u1833\u180b\u1820\u180b");
    }
}
