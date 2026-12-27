package steelfront;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.LinearGradientPaint;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;
import javax.swing.AbstractAction;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

public final class Main extends JPanel {
    private static final int W = 1040, H = 600;
    private static final Color RED = new Color(0xF03A28), LIGHT = new Color(0xE6E5EC), SOFT = new Color(0xC9C8D2), GREEN = new Color(0x2EE06F), YELLOW = new Color(0xFFC43D), LINE = new Color(0x45444F);
    private final Font mont = font("montserrat_bold.ttf"), silk = font("silkscreen.ttf"), body = font("b612.ttf");
    private final BufferedImage back = image("back.jpg"), title = image("title.png");
    private final Map<String, Rectangle> spots = new LinkedHashMap<>();
    private Game.Choice choice = Game.choice();
    private String hover = "", focus = "", held = "", note = "", latest, installed = Game.installed();
    private boolean bad, busy, panel;
    private double part;
    private long[] players;
    private boolean asked;

    public static void main(String[] args) throws Exception {
        if (List.of(args).contains("--check")) {
            try {
                Game.play(Game.choice(), (text, part) -> System.out.printf(java.util.Locale.ROOT, "%.2f %s%n", part, text));
            } catch (Trouble e) {
                System.err.println(e.getMessage());
                System.exit(1);
            }
            System.exit(0);
        }
        SwingUtilities.invokeLater(() -> {
            Main main = new Main();
            JFrame frame = new JFrame("Steelfront");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setIconImage(image("icon.png"));
            frame.setContentPane(main);
            frame.setResizable(false);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
            main.requestFocusInWindow();
            String shot = System.getenv("STEELFRONT_SHOT");
            if (shot != null) {
                main.capture(frame, shot);
            }
        });
    }

    private void capture(JFrame frame, String shot) {
        Timer first = new Timer(5000, e -> {
            save(shot + "-main.png");
            panel = true;
            save(shot + "-settings.png");
            panel = false;
            busy = true;
            part = 0.42;
            note = "Downloading game files, 61 of 134 MB";
            save(shot + "-busy.png");
            frame.dispose();
            System.exit(0);
        });
        first.setRepeats(false);
        first.start();
    }

    private void save(String path) {
        BufferedImage out = new BufferedImage(W, H, BufferedImage.TYPE_INT_RGB);
        Graphics g = out.createGraphics();
        paintComponent(g);
        g.dispose();
        try {
            ImageIO.write(out, "png", new java.io.File(path));
        } catch (java.io.IOException e) {
            throw new IllegalStateException(e);
        }
    }

    private Main() {
        setPreferredSize(new Dimension(W, H));
        setFocusable(true);
        setFocusTraversalKeysEnabled(false);
        MouseAdapter mouse = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                String now = at(e);
                setCursor(Cursor.getPredefinedCursor(now.isEmpty() ? Cursor.DEFAULT_CURSOR : Cursor.HAND_CURSOR));
                if (!now.equals(hover)) {
                    hover = now;
                    repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hover = "";
                repaint();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                held = at(e);
                focus = "";
                if (held.equals("memory")) {
                    slide(e.getX());
                }
                repaint();
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (held.equals("memory")) {
                    slide(e.getX());
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                String was = held;
                held = "";
                if (was.equals("memory")) {
                    store();
                } else if (was.equals(at(e))) {
                    press(was);
                }
                repaint();
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
        key(KeyEvent.VK_TAB, 0, () -> move(1));
        key(KeyEvent.VK_TAB, KeyEvent.SHIFT_DOWN_MASK, () -> move(-1));
        key(KeyEvent.VK_ENTER, 0, () -> press(focus));
        key(KeyEvent.VK_SPACE, 0, () -> press(focus));
        key(KeyEvent.VK_ESCAPE, 0, () -> panel = false);
        key(KeyEvent.VK_LEFT, 0, () -> nudge(-1));
        key(KeyEvent.VK_RIGHT, 0, () -> nudge(1));
        work(this::look);
        work(this::count);
        new Timer(30000, e -> work(this::count)).start();
    }

    private void key(int code, int mods, Runnable act) {
        String name = code + "/" + mods;
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(code, mods), name);
        getActionMap().put(name, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                act.run();
                repaint();
            }
        });
    }

    private static void work(Runnable r) {
        Thread t = new Thread(r, "work");
        t.setDaemon(true);
        t.start();
    }

    private void later(Runnable r) {
        SwingUtilities.invokeLater(() -> {
            r.run();
            repaint();
        });
    }

    private void look() {
        try {
            String version = Net.manifest().version();
            later(() -> {
                latest = version;
                if (installed == null && note.isEmpty()) {
                    say("You need a Minecraft: Java Edition account and the official launcher.", false);
                }
            });
        } catch (Trouble e) {
            later(() -> say(e.getMessage(), true));
        }
    }

    private void count() {
        long[] now = Net.players();
        later(() -> {
            players = now;
            asked = true;
        });
    }

    private void say(String text, boolean wrong) {
        note = text;
        bad = wrong;
    }

    private void store() {
        try {
            Game.keep(choice);
        } catch (Trouble e) {
            say(e.getMessage(), true);
        }
    }

    private String at(MouseEvent e) {
        String found = "";
        for (Map.Entry<String, Rectangle> s : spots.entrySet()) {
            if (s.getValue().contains(e.getPoint())) {
                found = s.getKey();
            }
        }
        return found;
    }

    private void move(int by) {
        List<String> all = new ArrayList<>(spots.keySet());
        if (!all.isEmpty()) {
            int i = all.indexOf(focus);
            focus = all.get(i < 0 ? by > 0 ? 0 : all.size() - 1 : Math.floorMod(i + by, all.size()));
        }
    }

    private void nudge(int by) {
        if (focus.equals("memory") && panel) {
            choice.memory = Math.max(2, Math.min(12, choice.memory + by));
            store();
        }
    }

    private void slide(int x) {
        Rectangle r = spots.get("memory");
        choice.memory = (int) Math.max(2, Math.min(12, Math.round(2 + 10.0 * (x - r.x - 8) / (r.width - 16))));
        repaint();
    }

    private void press(String what) {
        switch (what) {
            case "play" -> go();
            case "settings" -> panel = !panel;
            case "done" -> panel = false;
            case "lite" -> Game.low(choice, !choice.lite);
            case "shaders" -> choice.shaders = !choice.shaders;
            case "textures" -> choice.textures = !choice.textures;
            case "folder" -> {
                try {
                    Game.folder();
                } catch (Trouble e) {
                    say(e.getMessage(), true);
                }
            }
            default -> {
            }
        }
        if (List.of("lite", "shaders", "textures").contains(what)) {
            store();
        }
    }

    private void go() {
        if (busy) {
            return;
        }
        busy = true;
        panel = false;
        part = 0;
        say("", false);
        work(() -> {
            try {
                Game.play(choice, (text, p) -> later(() -> {
                    if (busy) {
                        say(text, false);
                        part = p;
                    }
                }));
                later(() -> say("Press Play in the Minecraft launcher. The Steelfront profile is already selected.", false));
            } catch (Trouble e) {
                later(() -> say(e.getMessage(), true));
            } catch (RuntimeException e) {
                later(() -> say("Something went wrong: " + e, true));
            }
            later(() -> {
                busy = false;
                installed = Game.installed();
            });
        });
    }

    private static Font font(String name) {
        try (InputStream in = Main.class.getResourceAsStream("/" + name)) {
            return Font.createFont(Font.TRUETYPE_FONT, in);
        } catch (Exception e) {
            return new Font(Font.SANS_SERIF, Font.BOLD, 12);
        }
    }

    private static BufferedImage image(String name) {
        try (InputStream in = Main.class.getResourceAsStream("/" + name)) {
            return ImageIO.read(in);
        } catch (Exception e) {
            throw new IllegalStateException(name, e);
        }
    }

    private static void words(Graphics2D g, Font font, float size, Color colour, String text, float x, float base) {
        g.setFont(font.deriveFont(size));
        g.setColor(colour);
        g.drawString(text, x, base);
    }

    private static void middle(Graphics2D g, Font font, float size, Color colour, String text, Rectangle r) {
        g.setFont(font.deriveFont(size));
        var shape = g.getFont().createGlyphVector(g.getFontRenderContext(), text).getVisualBounds();
        g.setColor(colour);
        g.drawString(text, (float) (r.x + (r.width - shape.getWidth()) / 2 - shape.getX()), (float) (r.y + (r.height - shape.getHeight()) / 2 - shape.getY()));
    }

    private static void block(Graphics2D g, Rectangle r, int cut, Color top, Color fill, Color low) {
        g.setColor(fill);
        g.fillRect(r.x + cut, r.y, r.width - 2 * cut, r.height);
        g.fillRect(r.x, r.y + cut, r.width, r.height - 2 * cut);
        g.setColor(top);
        g.fillRect(r.x + cut, r.y, r.width - 2 * cut, 3);
        g.setColor(low);
        g.fillRect(r.x + cut, r.y + r.height - 4, r.width - 2 * cut, 4);
    }

    private void ring(Graphics2D g, String name) {
        if (focus.equals(name)) {
            Rectangle r = spots.get(name);
            g.setColor(Color.WHITE);
            g.setStroke(new BasicStroke(2));
            g.drawRect(r.x - 4, r.y - 4, r.width + 7, r.height + 7);
        }
    }

    @Override
    protected void paintComponent(Graphics raw) {
        Graphics2D g = (Graphics2D) raw.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        spots.clear();
        double k = Math.max((double) W / back.getWidth(), (double) H / back.getHeight());
        int bw = (int) Math.ceil(back.getWidth() * k), bh = (int) Math.ceil(back.getHeight() * k);
        g.drawImage(back, (W - bw) / 2, (H - bh) / 2, bw, bh, null);
        g.setPaint(new LinearGradientPaint(0, 0, W, 0, new float[]{0, 0.36f, 0.62f}, new Color[]{new Color(10, 10, 13, 230), new Color(10, 10, 13, 140), new Color(10, 10, 13, 0)}));
        g.fillRect(0, 0, W, H);
        g.setPaint(new GradientPaint(0, H, new Color(10, 10, 13, 204), 0, H * 0.78f, new Color(10, 10, 13, 0)));
        g.fillRect(0, (int) (H * 0.78), W, H);
        int th = 320 * title.getHeight() / title.getWidth();
        g.drawImage(title, 34, 50, 320, th, null);
        int y = 50 + th + 34;
        g.setColor(!asked ? YELLOW : players != null ? GREEN : RED);
        g.fillPolygon(new int[]{40, 46, 52, 46}, new int[]{y - 5, y - 11, y - 5, y + 1}, 4);
        words(g, body, 14, Color.WHITE, !asked ? "Checking the server" : players != null ? "Online, " + players[0] + " of " + players[1] + " players" : "Server offline", 63, y);
        Rectangle play = new Rectangle(40, y + 20, 340, 66);
        boolean down = held.equals("play") && hover.equals("play");
        if (busy) {
            block(g, play, 3, new Color(0x4A4956), new Color(0x33323C), new Color(0x232229));
        } else {
            spots.put("play", play);
            block(g, play, 3, down ? new Color(0xA8281C) : new Color(0xFF7A6C), hover.equals("play") ? new Color(0xFF5341) : RED, new Color(0xA8281C));
        }
        middle(g, silk, 26, busy ? new Color(0xB9B8C4) : Color.WHITE, installed == null ? "INSTALL" : latest != null && !latest.equals(installed) ? "UPDATE" : "PLAY", new Rectangle(play.x, play.y + (down ? 2 : 0), play.width, play.height));
        int text = play.y + play.height + 28;
        if (busy) {
            g.setColor(new Color(0x0C0C10));
            g.fillRect(40, play.y + 80, 340, 12);
            g.setStroke(new BasicStroke(1));
            g.setColor(LINE);
            g.drawRect(40, play.y + 80, 339, 11);
            g.setColor(RED);
            g.fillRect(43, play.y + 83, (int) (334 * part), 6);
            text += 22;
        }
        g.setFont(body.deriveFont(14f));
        for (String line : wrap(g.getFontMetrics(), note, 340)) {
            words(g, body, 14, bad ? new Color(0xFFB4A9) : LIGHT, line, 40, text);
            text += 20;
        }
        FontMetrics small = g.getFontMetrics(body.deriveFont(13f));
        Rectangle link = new Rectangle(40, H - 40, small.stringWidth("Settings"), 24);
        if (!busy) {
            spots.put("settings", link);
        }
        words(g, body, 13, hover.equals("settings") ? new Color(0xFF7A6C) : Color.WHITE, "Settings", 40, H - 23);
        g.fillRect(40, H - 19, link.width, 1);
        String version = latest != null ? latest : installed;
        if (version != null) {
            words(g, body, 12, SOFT, "Version " + version, 60 + link.width, H - 23);
        }
        String legal = "Not an official Minecraft product. Not approved by or associated with Mojang or Microsoft.";
        words(g, body, 12, SOFT, legal, W - 24 - g.getFontMetrics(body.deriveFont(12f)).stringWidth(legal), H - 23);
        if (panel) {
            settings(g);
        }
        spots.keySet().forEach(s -> ring(g, s));
        g.dispose();
    }

    private void settings(Graphics2D g) {
        int x = W - 440, y = 74, w = 400, h = 412;
        g.setColor(new Color(0x19181D));
        g.fillRect(x - 9, y - 9, w + 18, h + 18);
        g.setColor(LINE);
        g.fillRect(x, y, w, h);
        g.setPaint(new GradientPaint(0, y, new Color(0x24232B), 0, y + h, new Color(0x18181D)));
        g.fillRect(x + 3, y + 3, w - 6, h - 6);
        words(g, silk, 24, RED, "Settings", x + 28, y + 50);
        words(g, mont, 14, Color.WHITE, "Memory for the game", x + 28, y + 90);
        String amount = choice.memory + " GB";
        words(g, mont, 14, YELLOW, amount, x + w - 28 - g.getFontMetrics(mont.deriveFont(14f)).stringWidth(amount), y + 90);
        Rectangle bar = new Rectangle(x + 28, y + 102, w - 56, 24);
        spots.put("memory", bar);
        int knob = bar.x + 8 + (bar.width - 16) * (Math.min(12, choice.memory) - 2) / 10;
        g.setColor(LINE);
        g.fillRect(bar.x, bar.y + 9, bar.width, 6);
        g.setColor(RED);
        g.fillRect(bar.x, bar.y + 9, knob - bar.x, 6);
        g.setColor(Color.WHITE);
        g.fillRect(knob - 8, bar.y + 4, 16, 16);
        row(g, "lite", choice.lite, "Low-end computer", "Lowest settings for the most frames.", x, y + 146, w);
        row(g, "shaders", choice.shaders, "Shaders", Game.MAC ? "Better light. Slow on many Macs." : "Better light. Turn off for more frames.", x, y + 206, w);
        row(g, "textures", choice.textures, "Faithful textures", "Sharper 64x blocks and items.", x, y + 266, w);
        button(g, "folder", "Open game folder", new Rectangle(x + 28, y + h - 68, 176, 40));
        button(g, "done", "Done", new Rectangle(x + 214, y + h - 68, 84, 40));
    }

    private void row(Graphics2D g, String name, boolean on, String label, String below, int x, int y, int w) {
        spots.put(name, new Rectangle(x + 24, y, w - 48, 46));
        words(g, mont, 14, Color.WHITE, label, x + 28, y + 18);
        words(g, body, 13, SOFT, below, x + 28, y + 37);
        int bx = x + w - 50, by = y + 12;
        g.setColor(on ? RED : new Color(0x0C0C10));
        g.fillRect(bx, by, 22, 22);
        g.setStroke(new BasicStroke(2));
        g.setColor(on ? new Color(0xFF7A6C) : hover.equals(name) ? SOFT : LINE);
        g.drawRect(bx + 1, by + 1, 20, 20);
        if (on) {
            g.setColor(Color.WHITE);
            g.setStroke(new BasicStroke(3));
            g.drawPolyline(new int[]{bx + 6, bx + 10, bx + 17}, new int[]{by + 11, by + 15, by + 7}, 3);
        }
    }

    private void button(Graphics2D g, String name, String label, Rectangle r) {
        spots.put(name, r);
        g.setColor(hover.equals(name) ? LINE : new Color(0x33323C));
        g.fill(r);
        g.setColor(new Color(0x4A4956));
        g.fillRect(r.x, r.y, r.width, 2);
        g.setColor(new Color(0x232229));
        g.fillRect(r.x, r.y + r.height - 2, r.width, 2);
        middle(g, mont, 14, Color.WHITE, label, r);
    }

    private static List<String> wrap(FontMetrics m, String text, int wide) {
        List<String> out = new ArrayList<>();
        String line = "";
        for (String word : text.split(" ")) {
            String next = line.isEmpty() ? word : line + " " + word;
            if (m.stringWidth(next) > wide && !line.isEmpty()) {
                out.add(line);
                line = word;
            } else {
                line = next;
            }
        }
        if (!line.isEmpty()) {
            out.add(line);
        }
        return out;
    }
}
