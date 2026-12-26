package sk.escape;

/** Casovac animacie vyhry: 3 sekundy konfiet a blikajuce meno. */
public final class WinFx {
    private static long start;
    private static boolean running;

    private WinFx() { }

    public static void start() {
        start = Round.now();
        running = true;
        Confetti.start();
    }

    public static void stop() {
        running = false;
        Confetti.stop();
    }

    public static float progress() {
        if (!running) return 1;
        return Math.min(1, (Round.now() - start) / 3000f);
    }

    public static boolean active() {
        return running && Round.now() - start < 3000;
    }

    /** Volane kazdy tik, aby konfety plynuli. */
    public static void update() {
        Confetti.tick();
    }
}
