package dev.minephone.apps;

import dev.minephone.core.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.Locale;

public final class CalendarApp implements App {
    private YearMonth month = YearMonth.now();

    public String name() { return "Calendar"; }
    public int iconColor() { return 0xFFD64545; }

    public void icon(Canvas c, int x, int y) {
        c.round(x + 5, y + 5, 16, 16, 3, 0xFFFFFFFF);
        c.centered(String.valueOf(LocalDate.now().getDayOfMonth()), x + 13, y + 10, 0xFF202024);
    }

    public void open() { month = YearMonth.now(); }

    public void render(PhoneUi ui, Canvas c) {
        Theme t = ui.theme();
        String title = month.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH) + " " + month.getYear();
        c.centered(title, 70, 48, t.text());
        ui.button(c, 10, 43, 16, 17, "<", t.card(), () -> month = month.minusMonths(1));
        ui.button(c, 114, 43, 16, 17, ">", t.card(), () -> month = month.plusMonths(1));
        String[] days = {"Mo", "Tu", "We", "Th", "Fr", "Sa", "Su"};
        for (int i = 0; i < 7; i++) c.centered(days[i], 19 + i * 17, 72, t.subtle());
        int offset = month.atDay(1).getDayOfWeek().getValue() - 1;
        LocalDate today = LocalDate.now();
        for (int d = 1; d <= month.lengthOfMonth(); d++) {
            int cell = offset + d - 1;
            int x = 19 + (cell % 7) * 17, y = 87 + (cell / 7) * 19;
            boolean isToday = month.atDay(d).equals(today);
            if (isToday) c.round(x - 8, y - 5, 16, 17, 8, t.accent());
            c.centered(String.valueOf(d), x, y, isToday ? 0xFFFFFFFF : t.text());
        }
        ui.button(c, 40, 215, 60, 20, "Today", t.card(), () -> month = YearMonth.now());
    }

    public void scroll(PhoneUi ui, int direction) { month = month.plusMonths(direction); }
}
