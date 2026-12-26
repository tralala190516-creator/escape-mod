package sk.escape;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

/** Pomocky: nahodne vybery a hlavy hracov. */
public final class Skins {
    private Skins() { }

    /** Nahodne cislo 0..n-1 pre dane semeno. */
    public static int pick(int n, long seed) {
        long x = seed * 6364136223846793005L + 1442695040888963407L;
        x ^= x >>> 33;
        x *= 0xff51afd7ed558ccdL;
        x ^= x >>> 33;
        return (int) Math.floorMod(x, Math.max(1, n));
    }

    public static String pickOne(Collection<String> names, long seed) {
        List<String> list = new ArrayList<>(names);
        if (list.isEmpty()) return "";
        return list.get(pick(list.size(), seed));
    }

    /** Farba pre hraca, ked nemame jeho hlavu. */
    public static int color(String name) {
        int h = Math.abs(name.hashCode());
        return 0xFF000000
                | ((60 + (h & 0x7F)) << 16)
                | ((60 + ((h >> 8) & 0x7F)) << 8)
                | (60 + ((h >> 16) & 0x7F));
    }

    /** Hlava hraca, alebo farebny stvorec, kym ju nemame. */
    public static void head(Object graphics, String name, int x, int y, int size) {
        Identifier skin = null;
        if (skin == null) {
            fill(graphics, x, y, x + size, y + size, color(name));
        }
    }

    public static void fill(Object graphics, int x0, int y0, int x1, int y1, int color) {
        // vykreslenie je v EscapeScreen, tu ostava iba farba
    }

    public static int width(String text) {
        return Minecraft.getInstance().font.width(text);
    }
}
