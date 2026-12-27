package dev.minephone.core;

public interface App {
    String name();
    int iconColor();
    /** Draws a white glyph inside a 26x26 icon at x,y. */
    void icon(Canvas c, int x, int y);
    /** Draws the app in the area below its title bar (see PhoneUi constants). */
    void render(PhoneUi ui, Canvas c);
    default void open() {}
    /** Website apps return their address. */
    default String url() { return null; }
    default void type(PhoneUi ui, String s) {}
    default void backspace(PhoneUi ui) {}
    default void enter(PhoneUi ui) {}
    default void scroll(PhoneUi ui, int direction) {}
    default boolean wantsText() { return false; }
    /** Returns true if the app handled "back" itself. */
    default boolean back(PhoneUi ui) { return false; }
}
