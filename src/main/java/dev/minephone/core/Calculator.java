package dev.minephone.core;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

/** Immediate-execution calculator, like the one on a phone. */
public final class Calculator {
    private static final MathContext MC = new MathContext(12, RoundingMode.HALF_UP);
    private String entry = "0";
    private BigDecimal stored;
    private char op = 0;
    private boolean fresh = true;

    public String display() { return entry; }

    public void press(char k) {
        if (k == 'C') { entry = "0"; stored = null; op = 0; fresh = true; return; }
        if (entry.equals("Error")) return;
        if (Character.isDigit(k)) {
            if (fresh || entry.equals("0")) entry = String.valueOf(k);
            else if (entry.length() < 14) entry += k;
            fresh = false;
        } else if (k == '.') {
            if (fresh) entry = "0.";
            else if (!entry.contains(".")) entry += ".";
            fresh = false;
        } else if (k == 'N') {
            entry = format(new BigDecimal(entry).negate());
        } else if (k == '%') {
            entry = format(new BigDecimal(entry).movePointLeft(2));
            fresh = false;
        } else if ("+-*/".indexOf(k) >= 0) {
            if (op != 0 && !fresh) apply();
            if (entry.equals("Error")) return;
            stored = new BigDecimal(entry);
            op = k;
            fresh = true;
        } else if (k == '=' && op != 0) {
            apply();
            op = 0;
            fresh = true;
        }
    }

    private void apply() {
        BigDecimal b = new BigDecimal(entry);
        if (op == '/' && b.signum() == 0) { entry = "Error"; op = 0; return; }
        BigDecimal r = switch (op) {
            case '+' -> stored.add(b, MC);
            case '-' -> stored.subtract(b, MC);
            case '*' -> stored.multiply(b, MC);
            default -> stored.divide(b, MC);
        };
        entry = format(r);
        stored = r;
    }

    private static String format(BigDecimal v) {
        if (v.signum() == 0) return "0";
        v = v.stripTrailingZeros();
        String plain = v.toPlainString();
        return plain.length() <= 16 ? plain : v.toString();
    }
}
