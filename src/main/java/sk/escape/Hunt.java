package sk.escape;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Vsetky hry kola: kto koho nahana a kdo prezije. */
public final class Hunt {
    private static final String[] MOBS = {"Zombie", "Husk", "Drowned", "Skeleton", "Creeper", "Witch", "Spider", "Pillager", "Vindicator", "Ravager"};

    private Hunt() { }

    public static void render(GuiGraphicsExtractor g, Font font, int width, int height, float t) {
        String mode = Round.mode();
        List<String> names = new ArrayList<>(Round.players);
        int cx = width / 2;
        int cy = height / 2;
        g.centeredText(font, mode.toUpperCase(), cx, 14, 0xFFFFD700);
        if (names.isEmpty()) {
            g.centeredText(font, "Cakam na hracov - napis !join do chatu", cx, cy, 0xFFFFFFFF);
            return;
        }
        switch (mode) {
            case "Escape marexooo" -> hunter(g, font, width, height, cx, cy, names, Round.HUNTER, t);
            case "Escape the Police" -> police(g, font, width, height, cx, cy, names, t);
            case "Sumo" -> sumo(g, font, width, height, names, t);
            case "Fortnite Prime" -> fortnite(g, font, width, height, cx, cy, names, t);
            case "Escape the Ehxy" -> runner(g, font, width, height, cx, cy, names, "Ehxy", 0xFFFF5555, t);
            case "Burb Escape" -> burb(g, font, width, height, cx, cy, names, t);
            case "Escape sirmir2" -> runner(g, font, width, height, cx, cy, names, "sirmir2", 0xFF55FFFF, t);
            case "Fart Escape" -> fart(g, font, width, height, cx, cy, names, t);
            default -> forging(g, font, width, height, cx, cy, names, t);
        }
    }

    /** Spolocna cast: kazdy hrac uteka zo stredu, chytač za nim. */
    private static void hunter(GuiGraphicsExtractor g, Font font, int width, int height, int cx, int cy,
                               List<String> names, String hunter, float t) {
        long seed = Round.seed();
        info(g, font, width, hunter + " nahana " + names.size() + " hracov");
        int caught = 0;
        for (int i = 0; i < names.size(); i++) {
            float px = (Skins.pick(200, seed + i * 17) - 100) / 100f;
            float py = (Skins.pick(200, seed + i * 31) - 100) / 100f;
            float dodge = (float) Math.sin(t * 9 + i) * 0.18f;
            int x = cx + (int) (px * t * (cx - 50)) + (int) (dodge * 20);
            int y = cy + (int) (py * t * (cy - 50));
            boolean got = t > 0.30f + i * 0.06f;
            if (got) caught++;
            tile(g, font, names.get(i), got ? "chyceny!" : "uteka", x, y, got ? 0xAAFF3333 : 0xAA33AA33);
        }
        // chytač
        int hx = cx + (int) (Math.sin(t * 5) * 120);
        int hy = cy + (int) (Math.cos(t * 4) * 60);
        tile(g, font, hunter, "chytac", hx, hy, 0xAAE0A000);
        bottom(g, font, width, height, "Zostava: " + Math.max(1, names.size() - caught) + " / " + names.size());
    }

    private static void police(GuiGraphicsExtractor g, Font font, int width, int height, int cx, int cy,
                              List<String> names, float t) {
        info(g, font, width, "Policia obkolesuje hracov");
        for (int i = 0; i < names.size(); i++) {
            double a = 2 * Math.PI * i / Math.max(1, names.size());
            int x = cx + (int) (Math.cos(a) * (cx - 60) * t);
            int y = cy + (int) (Math.sin(a) * (cy - 60) * t);
            boolean caught = t > 0.75f;
            tile(g, font, names.get(i), caught ? "zatceny" : "na slobode", x, y, caught ? 0xAAFF3333 : 0xAA33AA33);
        }
        for (int i = 0; i < 8; i++) {
            double a = 2 * Math.PI * i / 8;
            int x = cx + (int) (Math.cos(a) * cx * (1 - t * 0.75));
            int y = cy + (int) (Math.sin(a) * cy * (1 - t * 0.75));
            tile(g, font, "Policajt", "", x, y, 0xAA3355FF);
        }
        bottom(g, font, width, height, "Obkolesenie: " + (int) (t * 100) + "%");
    }

    private static void sumo(GuiGraphicsExtractor g, Font font, int width, int height, List<String> names, float t) {
        int ring = Math.min(width, height) / 3;
        int cx = width / 2, cy = height / 2;
        g.fill(cx - ring, cy - ring, cx + ring, cy + ring, 0xAA8B6231);
        info(g, font, width, "Sumo - kruh sa zmensuje");
        for (int i = 0; i < names.size(); i++) {
            double a = 2 * Math.PI * i / Math.max(1, names.size());
            float radius = ring * (1 - t * 0.55f);
            int x = cx + (int) (Math.cos(a) * radius);
            int y = cy + (int) (Math.sin(a) * radius);
            boolean pushed = t > 0.45f + i * 0.07f;
            tile(g, font, names.get(i), pushed ? "vypadol" : "tlaci sa", x, y, pushed ? 0xAAFF3333 : 0xAA33AA33);
        }
        bottom(g, font, width, height, "Kruh: " + (int) ((1 - t * 0.55f) * 100) + "%");
    }

    private static void fortnite(GuiGraphicsExtractor g, Font font, int width, int height, int cx, int cy,
                                 List<String> names, float t) {
        int storm = (int) (Math.min(cx, cy) * (1 - t * 0.8f));
        g.fill(cx - storm, cy - storm, cx + storm, cy + storm, 0x22AA55FF);
        g.fill(cx - storm, cy - storm, cx - storm + 4, cy + storm, 0xAA8844FF);
        g.fill(cx + storm - 4, cy - storm, cx + storm, cy + storm, 0xAA8844FF);
        g.fill(cx - storm, cy - storm, cx + storm, cy - storm + 4, 0xAA8844FF);
        g.fill(cx - storm, cy + storm - 4, cx + storm, cy + storm, 0xAA8844FF);
        info(g, font, width, "Fortnite Prime - búrka sa zatvára");
        for (int i = 0; i < names.size(); i++) {
            double a = 2 * Math.PI * i / Math.max(1, names.size());
            float r = Math.min(cx, cy) * (1 - t * 0.55f);
            int x = cx + (int) (Math.cos(a) * r);
            int y = cy + (int) (Math.sin(a) * r);
            boolean trapped = t > 0.6f + i * 0.05f;
            tile(g, font, names.get(i), trapped ? "v burke" : "vo vnutri", x, y, trapped ? 0xAAFF3333 : 0xAA33AA33);
        }
        bottom(g, font, width, height, "Burka: " + (int) ((1 - t * 0.8f) * 100) + "%");
    }

    private static void runner(GuiGraphicsExtractor g, Font font, int width, int height, int cx, int cy,
                               List<String> names, String hunter, int hunterColor, float t) {
        info(g, font, width, hunter + " utoci na hracov");
        for (int i = 0; i < names.size(); i++) {
            int y = 40 + i * 22;
            boolean hit = t > 0.3f + i * 0.07f;
            tile(g, font, names.get(i), hit ? "vyradeny" : "uhyba", 30, y, hit ? 0xAAFF3333 : 0xAA33AA33);
        }
        int hx = cx + (int) (Math.sin(t * 6) * 140);
        int hy = 40 + (int) (t * (height - 120));
        tile(g, font, hunter, "utoci", hx, hy, hunterColor);
        bottom(g, font, width, height, "V hre: " + Math.max(1, names.size() - (int) (t * names.size())));
    }

    private static void burb(GuiGraphicsExtractor g, Font font, int width, int height, int cx, int cy,
                             List<String> names, float t) {
        info(g, font, width, "Burb Escape - bubliny vystupuju");
        for (int i = 0; i < names.size(); i++) {
            int x = 40 + (i % 6) * 70;
            int y = height - 60 - (int) (t * (height - 140) * (0.4f + (i % 5) * 0.12f));
            tile(g, font, names.get(i), "bublina", x, y, 0xAA33AAAA);
        }
        bottom(g, font, width, height, "Kto vyplava najvyssie, vyhrava");
    }

    private static void fart(GuiGraphicsExtractor g, Font font, int width, int height, int cx, int cy,
                             List<String> names, float t) {
        info(g, font, width, "Fart Escape - obláčik ide po obrazovke");
        for (int i = 0; i < names.size(); i++) {
            int x = 40 + (i % 6) * 70;
            int y = 60 + (i / 6) * 60;
            boolean gassed = t > 0.25f + i * 0.08f;
            tile(g, font, names.get(i), gassed ? "v plyne" : "drzi sa", x, y, gassed ? 0xAA88AA33 : 0xAA33AA33);
        }
        for (int i = 0; i < 6; i++) {
            int gx = cx + (int) (Math.sin(t * 3 + i) * (cx - 60));
            int gy = 80 + (int) (t * (height - 180));
            tile(g, font, "Oblak", "", gx, gy, 0xAA99CC55);
        }
        bottom(g, font, width, height, "Vydrzat co najdlhsie");
    }

    private static void forging(GuiGraphicsExtractor g, Font font, int width, int height, int cx, int cy,
                                List<String> names, float t) {
        info(g, font, width, "Forcrafter Fat Ahh - brnenie sa zužuje");
        for (int i = 0; i < names.size(); i++) {
            int x = 40 + (i % 6) * 70;
            int y = 60 + (i / 6) * 60;
            boolean forged = t > 0.4f + i * 0.06f;
            tile(g, font, names.get(i), forged ? "vykutý" : "kuje", x, y, forged ? 0xAAFF8800 : 0xAA33AA33);
        }
        bottom(g, font, width, height, "Kdo zostane posledni, vyhrava");
    }

    private static void info(GuiGraphicsExtractor g, Font font, int width, String text) {
        g.centeredText(font, text, width / 2, 30, 0xFFFFFFFF);
    }

    private static void bottom(GuiGraphicsExtractor g, Font font, int width, int height, String text) {
        g.centeredText(font, text, width / 2, height - 46, 0xFFFFFFFF);
    }

    /** Mala karticka hraca: farebny blok, meno a stav. */
    private static void tile(GuiGraphicsExtractor g, Font font, String name, String state, int x, int y, int color) {
        int w = 8 + font.width(name) + (state.isEmpty() ? 0 : font.width(state) + 6);
        g.fill(x, y, x + w, y + 16, color);
        g.fill(x + 2, y + 2, x + 14, y + 14, Skins.color(name));
        g.text(font, name, x + 18, y + 4, 0xFFFFFFFF);
        if (!state.isEmpty()) g.text(font, state, x + 18 + font.width(name) + 6, y + 4, 0xFFFFDDDD);
    }

    public static String modeOf(String name) {
        return name.startsWith("Escape") ? Round.HUNTER + " nahana" : MOBS[Skins.pick(MOBS.length, name.hashCode())];
    }
}
