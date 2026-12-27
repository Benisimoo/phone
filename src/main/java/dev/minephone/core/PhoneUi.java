package dev.minephone.core;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Phone shell: frame, status bar, lock screen, home screen, animations and input routing. */
public final class PhoneUi {
    public static final int W = 140, H = 268;
    /** Where web pages are drawn. */
    public static final int WEB_X = 7, WEB_Y = 37, WEB_W = 126, WEB_H = 213;
    /** App content area. */
    public static final int LEFT = 10, RIGHT = 130, TOP = 38, BOTTOM = 250;
    private static final long ANIM_MS = 220;

    public final PhoneData data;
    public final Host host;
    private final Runnable saver;
    private final List<App> apps;
    private final List<Hit> hits = new ArrayList<>();

    private boolean locked;
    private App current;
    private long openedAt = System.currentTimeMillis();
    private long appOpenedAt;
    private long closingAt = -1;
    private String banner;
    private long bannerAt;
    private static final List<String> DOCK = List.of("Google", "Notes", "Calculator", "Settings");

    private record Hit(int x, int y, int w, int h, Runnable action) {}

    public PhoneUi(PhoneData data, Host host, Runnable saver, List<App> apps) {
        this.data = data;
        this.host = host;
        this.saver = saver;
        this.apps = apps;
        this.locked = data.lockScreen;
    }

    public Theme theme() { return data.darkMode ? Theme.DARK : Theme.LIGHT; }
    public void save() { saver.run(); }

    /** Shows a notification banner at the top of the phone. */
    public void notify(String message) {
        banner = message;
        bannerAt = System.currentTimeMillis();
    }

    public void hit(int x, int y, int w, int h, Runnable action) {
        hits.add(new Hit(x, y, w, h, action));
    }

    public void button(Canvas c, int x, int y, int w, int h, String label, int color, Runnable action) {
        c.round(x, y, w, h, 7, color);
        c.centered(label, x + w / 2, y + (h - 8) / 2, color == theme().card() ? theme().text() : 0xFFFFFFFF);
        hit(x, y, w, h, action);
    }

    private static float ease(float t) {
        float u = 1 - Math.max(0, Math.min(1, t));
        return 1 - u * u * u;
    }

    /** 0 = fully on screen, 1 = fully below the screen. */
    public float slide() {
        long now = System.currentTimeMillis();
        if (closingAt >= 0) return ease((now - closingAt) / (float) ANIM_MS);
        return 1 - ease((now - openedAt) / (float) ANIM_MS);
    }

    public void requestClose() {
        if (closingAt < 0) closingAt = System.currentTimeMillis();
    }

    public boolean finishedClosing() {
        return closingAt >= 0 && System.currentTimeMillis() - closingAt >= ANIM_MS;
    }

    public boolean webActive() { return !locked && current != null && current.url() != null; }

    public boolean inWeb(double x, double y) {
        return webActive() && x >= WEB_X && x < WEB_X + WEB_W && y >= WEB_Y && y < WEB_Y + WEB_H;
    }

    public boolean typing() { return !locked && current != null && current.wantsText(); }

    public void render(Canvas c) {
        hits.clear();
        if (!webActive()) host.closeWeb();
        Theme t = theme();
        int frame = Theme.CASES[data.caseColor];
        c.fill(-2, 56, 0, 84, frame);
        c.fill(W, 70, W + 2, 112, frame);
        c.round(0, 0, W, H, 22, frame);
        c.round(1, 1, W - 2, H - 2, 21, 0xFF55555E);
        c.round(2, 2, W - 4, H - 4, 20, 0xFF000000);

        boolean onWallpaper = locked || current == null;
        if (onWallpaper) wallpaper(c);
        else c.round(5, 5, W - 10, H - 10, 15, t.background());

        if (locked) lockScreen(c);
        else if (current == null) homeScreen(c);
        else appScreen(c);

        statusBar(c, onWallpaper ? 0xFFFFFFFF : t.text());
        notification(c);
        c.round(W / 2 - 22, 8, 44, 11, 6, 0xFF000000);

        // Home indicator
        c.round(W / 2 - 24, H - 11, 48, 3, 1, onWallpaper ? 0xCCFFFFFF : t.subtle());
        if (!locked) hit(W / 2 - 30, H - 16, 60, 12, () -> current = null);
    }

    private void notification(Canvas c) {
        if (banner == null || locked) return;
        long age = System.currentTimeMillis() - bannerAt;
        if (age > 2500) { banner = null; return; }
        float shown = Math.min(ease(age / (float) ANIM_MS), ease((2500 - age) / (float) ANIM_MS));
        int y = Math.round(-6 + 28 * shown);
        c.round(9, y, W - 18, 24, 9, 0xF02A2A32);
        c.round(14, y + 6, 12, 12, 4, 0xFF34C759);
        c.text(c.trim(banner, 92), 31, y + 8, 0xFFFFFFFF);
    }

    private void wallpaper(Canvas c) {
        int[] g = Theme.WALLPAPERS[data.wallpaper];
        int top = 5, height = H - 10, r = 15;
        for (int i = 0; i < height; i++) {
            int edge = Math.min(i, height - 1 - i);
            int inset = 0;
            if (edge < r) {
                double dy = r - edge - 0.5;
                inset = (int) Math.round(r - Math.sqrt(r * r - dy * dy));
            }
            c.fill(5 + inset, top + i, W - 5 - inset, top + i + 1, mix(g[0], g[1], i / (float) height));
        }
        if (data.wallpaper == Theme.WINTER) winter(c);
    }

    private void winter(Canvas c) {
        long time = System.currentTimeMillis() / 60;
        for (int i = 0; i < 34; i++) {
            int x = 9 + (i * 47) % 121;
            int y = 22 + (int) ((i * 71 + time / (2 + i % 3)) % 205);
            int size = i % 5 == 0 ? 2 : 1;
            c.fill(x, y, x + size, y + size, 0xCCFFFFFF);
        }
        tree(c, 24, 232, 15);
        tree(c, 112, 234, 20);
        tree(c, 94, 236, 11);
        c.round(5, 232, W - 10, H - 237, 14, 0xFFE8F1FA);
    }

    private static void tree(Canvas c, int cx, int base, int size) {
        for (int i = 0; i < size * 2; i++) {
            int half = 1 + (i % size) / 2 + i / 5;
            c.fill(cx - half, base - size * 2 + i, cx + half, base - size * 2 + i + 1, 0xFF1F5C47);
        }
    }

    private static int mix(int a, int b, float f) {
        int out = 0xFF000000;
        for (int shift = 0; shift <= 16; shift += 8) {
            int x = (a >> shift) & 255, y = (b >> shift) & 255;
            out |= (int) (x + (y - x) * f) << shift;
        }
        return out;
    }

    private void statusBar(Canvas c, int color) {
        c.text(LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm")), 13, 10, color);
        for (int i = 0; i < 4; i++) c.fill(100 + i * 3, 16 - i * 2, 102 + i * 3, 17, color);
        // Battery is decorative.
        c.fill(114, 10, 126, 17, color);
        c.fill(126, 12, 127, 15, color);
    }

    private void lockScreen(Canvas c) {
        LocalDateTime now = LocalDateTime.now();
        c.big(now.format(DateTimeFormatter.ofPattern("HH:mm")), W / 2, 50, 3.5f, 0xFFFFFFFF);
        c.centered(now.format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.ENGLISH)), W / 2, 85, 0xFFE8E8F0);
        c.centered("Click to unlock", W / 2, 232, 0xFFFFFFFF);
        hit(3, 3, W - 6, H - 6, () -> {
            locked = false;
            appOpenedAt = System.currentTimeMillis();
        });
    }

    private void zoomIn(Canvas c) {
        float s = 0.85f + 0.15f * ease((System.currentTimeMillis() - appOpenedAt) / (float) ANIM_MS);
        c.push();
        c.translate(W / 2f * (1 - s), H / 2f * (1 - s));
        c.scale(s);
    }

    private void homeScreen(Canvas c) {
        zoomIn(c);
        LocalDateTime now = LocalDateTime.now();
        c.big(now.format(DateTimeFormatter.ofPattern("HH:mm")), W / 2, 34, 3f, 0xFFFFFFFF);
        c.centered(now.format(DateTimeFormatter.ofPattern("EEE, d MMMM", Locale.ENGLISH)), W / 2, 62, 0xFFE8E8F0);
        c.round(8, 205, W - 16, 40, 13, 0x66FFFFFF);
        int grid = 0, dock = 0;
        for (App app : apps) {
            boolean docked = DOCK.contains(app.name());
            int slot = docked ? dock++ : grid++;
            int x = 12 + (slot % 4) * 30, y = docked ? 212 : 90 + (slot / 4) * 44;
            icon(c, app, x, y);
            if (!docked) {
                c.push();
                c.translate(x + 13, y + 30);
                c.scale(0.7f);
                c.centered(app.name(), 0, 0, 0xFFFFFFFF);
                c.pop();
            }
            hit(x - 2, y - 2, 30, docked ? 30 : 40, () -> openApp(app));
        }
        c.pop();
    }

    private static void icon(Canvas c, App app, int x, int y) {
        c.round(x, y + 1, 26, 26, 9, 0x55000000);
        c.round(x, y, 26, 26, 9, mix(app.iconColor(), 0xFFFFFFFF, 0.28f));
        c.round(x, y + 3, 26, 23, 8, app.iconColor());
        app.icon(c, x, y);
    }

    private void openApp(App app) {
        current = app;
        appOpenedAt = System.currentTimeMillis();
        app.open();
    }

    private void appScreen(Canvas c) {
        zoomIn(c);
        c.text("<", LEFT + 1, 25, theme().accent());
        c.centered(current.name(), W / 2, 25, theme().text());
        hit(LEFT - 4, 21, 22, 15, this::back);
        if (current.url() != null) {
            c.text("Reload", RIGHT - c.textWidth("Reload"), 25, theme().accent());
            hit(RIGHT - 40, 21, 44, 15, host::reloadWeb);
            host.drawWeb(c, current.url(), WEB_X, WEB_Y, WEB_W, WEB_H);
        }
        current.render(this, c);
        c.pop();
    }

    private void back() {
        if (current != null && !current.back(this)) current = null;
    }

    // ---- input, in phone coordinates ----

    public void click(double x, double y) {
        if (closingAt >= 0) return;
        for (int i = hits.size() - 1; i >= 0; i--) {
            Hit h = hits.get(i);
            if (x >= h.x && x < h.x + h.w && y >= h.y && y < h.y + h.h) {
                h.action.run();
                return;
            }
        }
    }

    public void scroll(int direction) { if (!locked && current != null) current.scroll(this, direction); }
    public void type(String s) { if (typing()) current.type(this, s); }
    public void backspace() { if (typing()) current.backspace(this); else if (!locked) back(); }
    public void enter() {
        if (locked) { locked = false; appOpenedAt = System.currentTimeMillis(); }
        else if (current != null) current.enter(this);
    }
}
