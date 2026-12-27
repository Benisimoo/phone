package dev.minephone.core;

public interface Host {
    void closePhone();
    String clipboard();
    void drawWeb(Canvas c, String url, int x, int y, int w, int h);
    void reloadWeb();
    void closeWeb();
    /** Day time of the current world in ticks, or -1 outside a world. */
    long worldDayTime();
}
