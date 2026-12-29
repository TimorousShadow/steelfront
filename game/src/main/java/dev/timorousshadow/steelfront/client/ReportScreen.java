package dev.timorousshadow.steelfront.client;

import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Theme;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class ReportScreen extends PaperScreen {
    private static final int ROWS = 17;
    private final Screen from;
    private CompletableFuture<String> reading, sending;
    private List<String> lines = List.of();
    private String text = "", note = "";
    private int first;

    public ReportScreen(Screen from) {
        super(Component.literal("Send game log"), 440, 300);
        this.from = from;
        reading = CompletableFuture.supplyAsync(Report::gather, Util.ioPool());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        if (minecraft.level == null) {
            g.fill(0, 0, width, height, 0xFF101014);
        }
        super.render(g, mouseX, mouseY, partial);
    }

    private boolean ready() {
        return !text.isEmpty() && sending == null;
    }

    @Override
    protected void draw(GuiGraphics g, float partial) {
        if (reading != null && reading.isDone()) {
            text = reading.isCompletedExceptionally() ? "" : reading.join();
            lines = text.lines().toList();
            first = 0;
            reading = null;
        }
        Theme.title(g, "Send game log", x + 18, y + 13, 18, Theme.RED);
        Draw.text(g, Face.TEXT, "Staff use this to find out why your game crashed, froze or lost the connection.", x + 18, y + 40, 6.8f, Theme.WHITE);
        Draw.text(g, Face.TEXT, "Removed first: chat, sign-in keys, your PC user name, IP addresses, emails and account IDs.", x + 18, y + 51, 6.8f, 0xFFB9B8C4);
        Draw.text(g, Face.TEXT, "Your Minecraft name is included. Logs are deleted after 14 days. This is exactly what is sent:", x + 18, y + 62, 6.8f, 0xFFB9B8C4);
        Theme.box(g, x + 18, y + 76, 404, 140, Theme.WELL);
        if (reading != null || lines.isEmpty()) {
            Draw.centre(g, Face.TEXT, reading != null ? "Reading your log" : "No log found", x + 220, y + 143, 7, Theme.MUTED);
        }
        Draw.window(g, x + 18, y + 76, 404, 140);
        for (int i = 0; i < ROWS && first + i < lines.size(); i++) {
            String line = lines.get(first + i);
            Draw.text(g, Face.TEXT, Draw.clip(Face.TEXT, line.length() > 160 ? line.substring(0, 160) : line, 5.4f, 388), x + 24, y + 81 + i * 7.8f, 5.4f, line.startsWith("=====") ? Theme.YELLOW : 0xFFB9B8C4);
        }
        Draw.unwindow(g);
        if (lines.size() > ROWS) {
            float bar = Math.max(12, 136f * ROWS / lines.size());
            Draw.rect(g, x + 418, y + 78 + (136 - bar) * first / (lines.size() - ROWS), 2, bar, 0xFF6B6A78);
        }
        Theme.box(g, x + 18, y + 224, 404, 20, Theme.FRAME);
        Theme.box(g, x + 18.8f, y + 224.8f, 402.4f, 18.4f, Theme.WELL);
        boolean blink = Util.getMillis() % 1000 < 500 && sending == null;
        String shown = note;
        while (Draw.width(Face.TEXT, shown, 7.2f) > 384) {
            shown = shown.substring(1);
        }
        Draw.text(g, Face.TEXT, note.isEmpty() ? "What happened? (optional)" : shown + (blink ? "_" : ""), x + 26, y + 234 - Draw.half(Face.TEXT, 7.2f), 7.2f, note.isEmpty() ? Theme.DIM : Theme.WHITE);
        String answer = sending != null && sending.isDone() ? sending.join() : "";
        if (answer.startsWith("-")) {
            Draw.text(g, Face.TEXT, answer.substring(1), x + 18, y + 266 - Draw.half(Face.TEXT, 7), 7, Theme.RED);
        } else if (!answer.isEmpty()) {
            Draw.text(g, Face.TEXT, "Sent, thank you. Tell staff this code:", x + 18, y + 266 - Draw.half(Face.TEXT, 7), 7, Theme.GREEN);
            Draw.text(g, Face.PIXEL, answer, x + 26 + Draw.width(Face.TEXT, "Sent, thank you. Tell staff this code:", 7), y + 266 - Draw.half(Face.PIXEL, 9), 9, Theme.WHITE);
        }
        boolean done = !answer.isEmpty() && !answer.startsWith("-");
        if (!done) {
            Theme.solid(g, "Cancel", x + 244, y + 256, 84, 20, 0xFF43424F, true, over(x + 244, y + 256, 84, 20), false);
        }
        Theme.solid(g, done ? "Close" : sending != null && !sending.isDone() ? "Sending" : "Send", x + 338, y + 256, 84, 20, Theme.RED, done || ready() || !answer.isEmpty(), over(x + 338, y + 256, 84, 20), false);
    }

    @Override
    protected boolean press(int button) {
        boolean done = sending != null && sending.isDone() && !sending.join().startsWith("-");
        if (over(x + 244, y + 256, 84, 20) && !done) {
            click(1);
            onClose();
            return true;
        }
        if (over(x + 338, y + 256, 84, 20)) {
            if (done) {
                click(1);
                onClose();
            } else if (!text.isEmpty() && (sending == null || sending.isDone())) {
                click(1);
                sending = Report.send(text, note);
                sending.thenAccept(a -> {
                    if (!a.startsWith("-")) {
                        minecraft.execute(Report::seen);
                    }
                });
            }
            return true;
        }
        return false;
    }

    @Override
    public void onClose() {
        Report.seen();
        minecraft.setScreen(from);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double by) {
        first = Mth.clamp(first - (int) Math.signum(by) * (hasShiftDown() ? 60 : 4), 0, Math.max(0, lines.size() - ROWS));
        return true;
    }

    @Override
    public boolean charTyped(char c, int mods) {
        if (note.length() < 200 && c >= ' ' && c != 127 && sending == null) {
            note += c;
        }
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key == 259) {
            note = note.isEmpty() ? "" : note.substring(0, note.length() - 1);
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }
}
