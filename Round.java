package sk.escape;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.io.BufferedReader;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.function.LongSupplier;
import javax.net.ssl.SSLSocketFactory;
import net.minecraft.client.Minecraft;

/** Chat, prihlasovanie a stav kola. Bezi dalej aj ked zavries obrazovku. */
public final class Round {
    public enum Source { MANUAL, TWITCH }

    /** Vsetky rezimy. Prvy je hlavny chytač. */
    public static final String[] MODES = {
            "Escape marexooo", "Escape the Police", "Sumo", "Fortnite Prime",
            "Escape the Ehxy", "Burb Escape", "Escape sirmir2", "Fart Escape", "Forcrafter Fat Ahh"
    };
    public static final String HUNTER = "marexooo";

    public static volatile int modeIndex;
    public static volatile int duration = 60;
    public static volatile String prize = "1 000 000";
    public static volatile Source source = Source.MANUAL;
    public static volatile boolean live;
    public static volatile boolean finished;
    public static volatile long start;
    public static volatile String winner = "";
    public static final Set<String> players = new LinkedHashSet<>();
    public static volatile String channel = "", status = "Nepripojene";
    public static volatile int joinCount;

    private static volatile Socket socket;
    private static volatile int session;
    /** Ako precitat cas; da sa prepnut pre testovanie. */
    public static LongSupplier clock = System::currentTimeMillis;

    private Round() { }

    public static long now() { return clock.getAsLong(); }

    public static String mode() { return MODES[Math.max(0, Math.min(modeIndex, MODES.length - 1))]; }

    public static long seed() { return start * 31L + modeIndex * 7L; }

    /** 0..1, ako daleko je kolo. */
    public static float progress() {
        if (!live) return 1;
        float p = (now() - start) / (duration * 1000f);
        return Math.max(0, Math.min(1, p));
    }

    public static long secondsLeft() {
        return Math.max(0, (start + duration * 1000L - now() + 999) / 1000);
    }

    public static void begin() {
        players.clear();
        winner = "";
        joinCount = 0;
        WinFx.stop();
        start = now();
        live = true;
        finished = false;
    }

    public static void finish() {
        winner = players.isEmpty() ? "" : Skins.pickOne(players, start * 17L + modeIndex);
        live = false;
        finished = true;
        WinFx.start();
    }

    public static void reset() {
        live = false;
        finished = false;
        players.clear();
        winner = "";
        WinFx.stop();
    }

    public static void tick() {
        WinFx.update();
        if (live && now() - start >= duration * 1000L) finish();
    }

    /** Riadok z chatu. */
    public static void onChat(String user, String text) {
        String message = text.trim().toLowerCase();
        if (message.equals("!join") || message.equals("-join") || message.startsWith("!join ")) {
            if (live && !players.contains(user)) {
                players.add(user);
                joinCount++;
            }
        }
    }

    // ---- chat ----

    public static void reconnect() {
        String name = channel.trim().toLowerCase().replaceAll("[^a-z0-9_]", "");
        if (name.isEmpty()) {
            status = "Zadaj meno kanala";
            return;
        }
        close();
        int my = ++session;
        status = "Pripajam...";
        Thread thread = new Thread(() -> run(name, my), "escape-chat");
        thread.setDaemon(true);
        thread.start();
    }

    private static void close() {
        try {
            if (socket != null) socket.close();
        } catch (IOException ignored) {
            // zatvarame, chyba nie je podstatna
        }
    }

    private static void run(String channel, int my) {
        try (Socket s = SSLSocketFactory.getDefault().createSocket("irc.chat.twitch.tv", 6697)) {
            socket = s;
            BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream(), StandardCharsets.UTF_8));
            Writer out = new OutputStreamWriter(s.getOutputStream(), StandardCharsets.UTF_8);
            out.write("NICK justinfan" + (10000 + (int) (Math.random() * 80000)) + "\r\nJOIN #" + channel + "\r\n");
            out.flush();
            String line;
            while (my == session && (line = in.readLine()) != null) {
                if (line.startsWith("PING")) {
                    out.write("PONG :tmi.twitch.tv\r\n");
                    out.flush();
                    continue;
                }
                if (line.contains(" JOIN #")) status = "Pripojene: " + channel;
                int msg = line.indexOf(" PRIVMSG #");
                int bang = line.indexOf('!');
                int textStart = msg < 0 ? -1 : line.indexOf(" :", msg);
                if (msg < 0 || bang < 1 || textStart < 0) continue;
                String user = line.substring(1, bang);
                String body = line.substring(textStart + 2);
                Minecraft.getInstance().execute(() -> onChat(user, body));
            }
            if (my == session) status = "Odpojene";
        } catch (IOException e) {
            if (my == session) status = "Chyba pripojenia";
        }
    }
}
