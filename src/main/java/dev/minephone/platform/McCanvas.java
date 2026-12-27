package dev.minephone.platform;

import dev.minephone.core.Canvas;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

record McCanvas(GuiGraphics g, Font font) implements Canvas {
    public void fill(int x1, int y1, int x2, int y2, int argb) { g.fill(x1, y1, x2, y2, argb); }
    public void text(String s, int x, int y, int argb) { g.drawString(font, s, x, y, argb, false); }
    public int textWidth(String s) { return font.width(s); }
    public String trim(String s, int maxWidth) { return font.plainSubstrByWidth(s, maxWidth); }
    public void push() { g.pose().pushMatrix(); }
    public void translate(float x, float y) { g.pose().translate(x, y); }
    public void scale(float s) { g.pose().scale(s, s); }
    public void pop() { g.pose().popMatrix(); }
}
