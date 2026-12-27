package dev.minephone.apps;

import dev.minephone.core.*;

public final class SettingsApp implements App {
    public String name() { return "Settings"; }
    public int iconColor() { return 0xFF6E6E78; }

    public void icon(Canvas c, int x, int y) {
        c.fill(x + 11, y + 4, x + 15, y + 22, 0xFFFFFFFF);
        c.fill(x + 4, y + 11, x + 22, y + 15, 0xFFFFFFFF);
        c.round(x + 7, y + 7, 12, 12, 6, 0xFFFFFFFF);
        c.round(x + 10, y + 10, 6, 6, 3, iconColor());
    }

    private void row(PhoneUi ui, Canvas c, int y, String label, String value, Runnable action) {
        Theme t = ui.theme();
        c.round(10, y, 120, 32, 8, t.card());
        c.text(label, 17, y + 6, t.text());
        c.text(value, 17, y + 19, t.accent());
        ui.hit(10, y, 120, 32, () -> {
            action.run();
            ui.save();
        });
    }

    public void render(PhoneUi ui, Canvas c) {
        PhoneData d = ui.data;
        row(ui, c, 42, "Appearance", d.darkMode ? "Dark" : "Light", () -> d.darkMode = !d.darkMode);
        row(ui, c, 78, "Wallpaper", Theme.WALLPAPER_NAMES[d.wallpaper],
            () -> d.wallpaper = (d.wallpaper + 1) % Theme.WALLPAPERS.length);
        row(ui, c, 114, "Phone case", Theme.CASE_NAMES[d.caseColor],
            () -> d.caseColor = (d.caseColor + 1) % Theme.CASES.length);
        row(ui, c, 150, "Lock screen", d.lockScreen ? "On" : "Off", () -> d.lockScreen = !d.lockScreen);
    }
}
