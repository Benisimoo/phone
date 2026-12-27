package dev.minephone.apps;

import dev.minephone.core.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class ClockApp implements App {
    private long startedAt = -1;
    private long banked;

    public String name() { return "Clock"; }
    public int iconColor() { return 0xFF26262E; }

    public void icon(Canvas c, int x, int y) {
        c.round(x + 4, y + 4, 18, 18, 9, 0xFFFFFFFF);
        c.fill(x + 12, y + 7, x + 14, y + 14, 0xFF26262E);
        c.fill(x + 12, y + 12, x + 19, y + 14, 0xFF26262E);
    }

    private long elapsed() {
        return banked + (startedAt < 0 ? 0 : System.currentTimeMillis() - startedAt);
    }

    public void render(PhoneUi ui, Canvas c) {
        Theme t = ui.theme();
        c.round(10, 40, 120, 48, 9, t.card());
        c.centered("Real time", 70, 46, t.subtle());
        c.big(LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")), 70, 61, 2f, t.text());

        c.round(10, 94, 120, 48, 9, t.card());
        long ticks = ui.host.worldDayTime();
        String mc = "--:--";
        String day = "Join a world";
        if (ticks >= 0) {
            long today = ticks % 24000;
            mc = String.format(Locale.ROOT, "%02d:%02d", (today / 1000 + 6) % 24, today % 1000 * 60 / 1000);
            day = "Day " + (ticks / 24000 + 1);
        }
        c.centered("Minecraft time - " + day, 70, 100, t.subtle());
        c.big(mc, 70, 115, 2f, t.text());

        c.round(10, 148, 120, 82, 9, t.card());
        c.centered("Stopwatch", 70, 154, t.subtle());
        long ms = elapsed();
        c.big(String.format(Locale.ROOT, "%02d:%02d.%02d", ms / 60000, ms / 1000 % 60, ms / 10 % 100), 70, 170, 2f, t.text());
        ui.button(c, 17, 198, 50, 22, startedAt < 0 ? "Start" : "Stop",
            startedAt < 0 ? 0xFF2F9E55 : 0xFFC0453F, () -> {
                if (startedAt < 0) startedAt = System.currentTimeMillis();
                else { banked = elapsed(); startedAt = -1; }
            });
        ui.button(c, 73, 198, 50, 22, "Reset", t.accent(), () -> { banked = 0; startedAt = -1; });
    }
}
