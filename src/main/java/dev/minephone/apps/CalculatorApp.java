package dev.minephone.apps;

import dev.minephone.core.*;

public final class CalculatorApp implements App {
    private static final String KEYS = "CN%/789*456-123+0.=";
    private final Calculator calc = new Calculator();

    public String name() { return "Calculator"; }
    public int iconColor() { return 0xFFF08A24; }

    public void icon(Canvas c, int x, int y) {
        c.fill(x + 6, y + 8, x + 20, y + 11, 0xFFFFFFFF);
        c.fill(x + 6, y + 15, x + 20, y + 18, 0xFFFFFFFF);
    }

    public void render(PhoneUi ui, Canvas c) {
        Theme t = ui.theme();
        String shown = calc.display();
        float size = Math.min(3f, 116f / Math.max(1, c.textWidth(shown)));
        c.big(shown, 70, 55, size, t.text());
        int slot = 0;
        for (char k : KEYS.toCharArray()) {
            int w = k == '0' ? 57 : 27;
            int x = 10 + (slot % 4) * 31, y = 94 + (slot / 4) * 31;
            String label = k == 'N' ? "+/-" : k == '*' ? "x" : String.valueOf(k);
            int color = "/*-+=".indexOf(k) >= 0 ? 0xFFF08A24 : t.card();
            ui.button(c, x, y, w, 27, label, color, () -> calc.press(k));
            slot += k == '0' ? 2 : 1;
        }
    }

    public boolean wantsText() { return true; }

    public void type(PhoneUi ui, String s) {
        for (char k : s.toCharArray()) {
            if (k == 'c') k = 'C';
            if (k == 'x') k = '*';
            if (k == ',') k = '.';
            if ("0123456789.+-*/=%C".indexOf(k) >= 0) calc.press(k);
        }
    }

    public void enter(PhoneUi ui) { calc.press('='); }
}
