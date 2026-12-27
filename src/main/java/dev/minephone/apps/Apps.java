package dev.minephone.apps;

import dev.minephone.core.App;
import java.util.List;

public final class Apps {
    /** Apps live as long as the game, so the stopwatch keeps running while the phone is closed. */
    public static final List<App> ALL = List.of(
        new ClockApp(), new CalculatorApp(), new CalendarApp(),
        new NotesApp(),
        new WebApp("Google", "https://www.google.com/", 0xFF4285F4), new SettingsApp(),
        new WebApp("Discord", "https://discord.com/app", 0xFF5865F2),
        new WebApp("TikTok", "https://www.tiktok.com/", 0xFF111114));

    private Apps() {}
}
