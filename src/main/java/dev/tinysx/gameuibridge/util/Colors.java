package dev.tinysx.gameuibridge.util;

/** "#RRGGBB" / "RRGGBB" -> 0xRRGGBB, or -1. */
public final class Colors {
    private Colors() {}

    public static int parse(String s) {
        if (s == null) return -1;
        String h = s.startsWith("#") ? s.substring(1) : s;
        if (!h.matches("(?i)[0-9a-f]{6}")) return -1;
        return Integer.parseInt(h, 16);
    }
}
