package sk.escape;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Jedna obrazovka: vyber, nastavenie a cela obrazovka s hrou. */
public class EscapeScreen extends Screen {
    private enum View { PICK, SETUP, ROUND }
    private View view = View.PICK;

    public EscapeScreen() { super(Component.literal("Escape Mod")); }

    @Override
    public boolean isPauseScreen() { return false; }

    @Override
    protected void init() {
        int cx = width / 2;
        if (view == View.ROUND) return;
        if (view == View.PICK) {
            for (int i = 0; i < Round.MODES.length; i++) {
                final int index = i;
                String label = (i == Round.modeIndex ? "> " : "") + Round.MODES[i];
                int w = 150;
                button(label, cx - 158 + (i % 2) * 162, 30 + (i / 2) * 24, w,
                        () -> { Round.modeIndex = index; view = View.SETUP; rebuildWidgets(); });
            }
            return;
        }
        // SETUP
        field(cx, 40, Round.prize, v -> Round.prize = v);
        field(cx, 64, Round.channel, v -> Round.channel = v);
        button("Cas: " + Round.duration + "s", cx - 158, 92, 103, () -> {
            Round.duration = Round.duration >= 180 ? 30 : Round.duration + 30;
            rebuildWidgets();
        });
        button(Round.source == Round.Source.TWITCH ? "Zdroj: Twitch" : "Zdroj: Rucne", cx - 51, 92, 103, () -> {
            Round.source = Round.source == Round.Source.TWITCH ? Round.Source.MANUAL : Round.Source.TWITCH;
            rebuildWidgets();
        });
        button("Pripojit Twitch", cx + 56, 92, 103, Round::reconnect);
        button("START HRY", cx - 158, 124, 150, () -> {
            Round.begin();
            view = View.ROUND;
            rebuildWidgets();
        });
        button("Test hrac", cx + 6, 124, 150, () -> Round.onChat("test_hrac", "!join"));
        button("Naspat", cx - 158, height - 30, 103, () -> { view = View.PICK; rebuildWidgets(); });
    }

    private void button(String label, int x, int y, int w, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(label), b -> action.run()).bounds(x, y, w, 20).build());
    }

    private void field(int cx, int y, String value, java.util.function.Consumer<String> save) {
        EditBox box = new EditBox(font, cx - 105, y, 210, 20, Component.empty());
        box.setMaxLength(48);
        box.setValue(value);
        box.setResponder(save);
        addRenderableWidget(box);
    }

    @Override
    public void tick() {
        Round.tick();
        if (view == View.ROUND && Round.finished) {
            // kolo skoncilo, nechame obrazovku s vysledkom
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        int cx = width / 2;
        switch (view) {
            case PICK -> {
                g.centeredText(font, "ESCAPE MOD", cx, 12, 0xFFFFD700);
                g.centeredText(font, "Vyber hru, potom nastav a startuj", cx, height - 40, 0xFFAAAAAA);
            }
            case SETUP -> {
                g.centeredText(font, Round.mode().toUpperCase(), cx, 12, 0xFFFFD700);
                g.text(font, "Prize", cx - 158, 44, 0xFFFFFFFF);
                g.text(font, "Twitch kanal", cx - 158, 68, 0xFFFFFFFF);
                g.centeredText(font, Round.source == Round.Source.TWITCH ? Round.status : "Chat: rucne (napr. test hrac)", cx, 152, 0xFFAAAAAA);
                g.centeredText(font, "Hraci sa hlasia cez !join", cx, 168, 0xFFAAAAAA);
            }
            case ROUND -> {
                if (Round.live) {
                    g.fill(0, 0, width, height, 0xCC101018);
                    g.centeredText(font, "Prize: " + Round.prize, cx, 44, 0xFFFFFFFF);
                    g.centeredText(font, Round.secondsLeft() + "s   " + Round.players.size() + " hracov", cx, height - 30, 0xFFFFFFFF);
                } else {
                    g.fill(0, 0, width, height, 0xCC101018);
                    g.centeredText(font, "KOLO SKONCILO", cx, 44, 0xFFFFD700);
                }
                Hunt.render(g, font, width, height, Round.progress());
                Confetti.banner(g, font, Round.winner, width, height);
            }
        }
    }

    @Override
    public boolean keyPressed(net.minecraft.client.input.KeyEvent event) {
        if (view == View.ROUND && event.key() == com.mojang.blaze3d.platform.InputConstants.KEY_O) {
            view = View.PICK;
            rebuildWidgets();
            return true;
        }
        return super.keyPressed(event);
    }
}
