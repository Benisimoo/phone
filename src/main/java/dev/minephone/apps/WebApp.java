package dev.minephone.apps;

import dev.minephone.core.*;

/** An official website shown on the phone screen. */
public final class WebApp implements App {
    private final String name, url;
    private final int color;

    WebApp(String name, String url, int color) {
        this.name = name;
        this.url = url;
        this.color = color;
    }

    public String name() { return name; }
    public int iconColor() { return color; }
    public String url() { return url; }
    public void render(PhoneUi ui, Canvas c) {}

    public void icon(Canvas c, int x, int y) {
        if (name.equals("Google")) {
            c.round(x + 4, y + 4, 18, 18, 9, 0xFFFFFFFF);
            c.big("G", x + 13, y + 6, 2f, 0xFF4285F4);
        } else if (name.equals("Discord")) {
            c.round(x + 5, y + 7, 16, 12, 5, 0xFFFFFFFF);
            c.round(x + 8, y + 11, 3, 4, 1, color);
            c.round(x + 15, y + 11, 3, 4, 1, color);
        } else {
            note(c, x + 7, y + 6, 0xFF25F4EE);
            note(c, x + 9, y + 7, 0xFFFE2C55);
            note(c, x + 8, y + 6, 0xFFFFFFFF);
        }
    }

    private static void note(Canvas c, int x, int y, int tint) {
        c.fill(x + 6, y, x + 9, y + 12, tint);
        c.fill(x + 9, y + 2, x + 12, y + 5, tint);
        c.round(x, y + 8, 9, 7, 3, tint);
    }
}
