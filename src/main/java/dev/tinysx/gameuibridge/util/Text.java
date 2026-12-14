package dev.tinysx.gameuibridge.util;

/** Small text helpers shared by the modules. */
public final class Text {

    private Text() {}

    /** Removes &amp;/§ colour codes, hex colours and MiniMessage tags. */
    public static String strip(String s) {
        if (s == null) return "";
        return s.replaceAll("(?i)[&§]#[0-9a-f]{6}", "")
                .replaceAll("(?i)[&§]x([&§][0-9a-f]){6}", "")
                .replaceAll("(?i)[&§][0-9a-fk-or]", "")
                .replaceAll("<[^>]+>", "")
                .trim();
    }

    public static int parseInt(String s) {
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    public static String yes(boolean b) { return b ? "yes" : "no"; }

    /** Whole numbers without ".0", others with up to two decimals. */
    public static String number(double d) {
        return d == Math.rint(d) ? String.valueOf((long) d) : String.format(java.util.Locale.ROOT, "%.2f", d).replaceAll("0+$", "");
    }
}
