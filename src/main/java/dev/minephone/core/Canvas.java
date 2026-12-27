package dev.minephone.core;

/** The only drawing surface the phone knows. Porting to another version means reimplementing this. */
public interface Canvas {
    void fill(int x1, int y1, int x2, int y2, int argb);
    void text(String s, int x, int y, int argb);
    int textWidth(String s);
    String trim(String s, int maxWidth);
    void push();
    void translate(float x, float y);
    void scale(float s);
    void pop();

    /** Rounded rectangle, drawn at 4x resolution so the corners look smooth. */
    default void round(int x, int y, int w, int h, int r, int argb) {
        push();
        scale(0.25f);
        x *= 4; y *= 4; w *= 4; h *= 4;
        r = Math.min(r * 4, Math.min(w, h) / 2);
        for (int i = 0; i < r; i++) {
            double dy = r - i - 0.5;
            int inset = (int) Math.round(r - Math.sqrt(r * r - dy * dy));
            fill(x + inset, y + i, x + w - inset, y + i + 1, argb);
            fill(x + inset, y + h - i - 1, x + w - inset, y + h - i, argb);
        }
        fill(x, y + r, x + w, y + h - r, argb);
        pop();
    }

    default void centered(String s, int cx, int y, int argb) {
        text(s, cx - textWidth(s) / 2, y, argb);
    }

    default void big(String s, int cx, int y, float size, int argb) {
        push();
        translate(cx, y);
        scale(size);
        text(s, -textWidth(s) / 2, 0, argb);
        pop();
    }
}
