package dev.minephone.platform;

import com.mojang.blaze3d.platform.InputConstants;
import dev.minephone.apps.Apps;
import dev.minephone.core.Canvas;
import dev.minephone.core.Host;
import dev.minephone.core.PhoneUi;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public final class PhoneScreen extends Screen implements Host {
    private final PhoneUi ui = new PhoneUi(ConfigStore.get(), this, ConfigStore::save, Apps.ALL);
    private final WebView web = new WebView();
    private float scale = 1, left, top;
    private boolean pressedInWeb;
    private boolean pointerOnPhone = true;

    public PhoneScreen() {
        super(Component.literal("MinePhone"));
    }

    private void layout() {
        float fit = (height - 2) / (float) PhoneUi.H;
        scale = fit >= 2 ? 2 : fit >= 1 ? 1 : fit;
        left = Math.round(width - PhoneUi.W * scale - 12);
        top = Math.round((height - PhoneUi.H * scale) / 2);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        if (ui.finishedClosing()) {
            minecraft.setScreen(null);
            return;
        }
        layout();
        pointerOnPhone = mouseX >= left && mouseX < left + PhoneUi.W * scale
            && mouseY >= top && mouseY < top + PhoneUi.H * scale;
        McCanvas canvas = new McCanvas(g, font);
        canvas.push();
        canvas.translate(left, top + ui.slide() * (height - top));
        canvas.scale(scale);
        ui.render(canvas);
        canvas.pop();
    }

    /** No blur or dimming: the world stays visible around the phone. */
    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {}

    /**
     * Singleplayer only: servers often treat walking with a menu open as cheating.
     * While typing or browsing, move the mouse off the phone to walk.
     */
    private boolean walking() {
        return minecraft.hasSingleplayerServer()
            && !(pointerOnPhone && (ui.typing() || ui.webActive()));
    }

    private KeyMapping[] moveKeys() {
        var o = minecraft.options;
        return new KeyMapping[] {o.keyUp, o.keyDown, o.keyLeft, o.keyRight, o.keyJump};
    }

    @Override
    public void tick() {
        boolean walk = walking();
        long window = GLFW.glfwGetCurrentContext();
        for (KeyMapping mapping : moveKeys()) {
            var key = KeyBindingHelper.getBoundKeyOf(mapping);
            boolean held = walk && key.getType() == InputConstants.Type.KEYSYM && key.getValue() > 0
                && GLFW.glfwGetKey(window, key.getValue()) == GLFW.GLFW_PRESS;
            mapping.setDown(held);
        }
    }

    private boolean isMoveKey(KeyEvent event) {
        for (KeyMapping mapping : moveKeys()) if (mapping.matches(event)) return true;
        return false;
    }

    private double phoneX(double x) { return (x - left) / scale; }
    private double phoneY(double y) { return (y - top) / scale; }

    /** Screen pixels per phone unit, so pages are rendered sharp. */
    private double density() {
        double guiScale = minecraft.getWindow().getGuiScale();
        return guiScale * scale;
    }

    private int webX(double x) { return (int) ((phoneX(x) - PhoneUi.WEB_X) * density()); }
    private int webY(double y) { return (int) ((phoneY(y) - PhoneUi.WEB_Y) * density()); }

    private MouseButtonEvent toWeb(MouseButtonEvent event) {
        return new MouseButtonEvent(webX(event.x()), webY(event.y()), event.buttonInfo());
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (web.browser != null && ui.inWeb(phoneX(event.x()), phoneY(event.y()))) {
            pressedInWeb = true;
            web.browser.onMouseClicked(toWeb(event), doubleClick);
            return true;
        }
        if (event.button() != 0) return false;
        ui.click(phoneX(event.x()), phoneY(event.y()));
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (pressedInWeb && web.browser != null) web.browser.onMouseReleased(toWeb(event));
        pressedInWeb = false;
        return true;
    }

    @Override
    public void mouseMoved(double x, double y) {
        if (web.browser != null && ui.inWeb(phoneX(x), phoneY(y))) web.browser.onMouseMoved(webX(x), webY(y));
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (web.browser != null && ui.inWeb(phoneX(mouseX), phoneY(mouseY))) {
            web.browser.onMouseScrolled(webX(mouseX), webY(mouseY), scrollY);
        } else if (scrollY != 0) {
            ui.scroll(scrollY > 0 ? -1 : 1);
        }
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int key = event.key();
        if (key == GLFW.GLFW_KEY_ESCAPE) {
            ui.requestClose();
        } else if (walking() && isMoveKey(event)) {
            return true;
        } else if (ui.webActive()) {
            if (web.browser != null) web.browser.onKeyPressed(event);
        } else if (!ui.typing() && MinePhoneClient.openKey.matches(event)) {
            ui.requestClose();
        } else if (key == GLFW.GLFW_KEY_BACKSPACE) {
            ui.backspace();
        } else if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
            ui.enter();
        } else if (event.isPaste()) {
            ui.type(clipboard());
        }
        return true;
    }

    @Override
    public boolean keyReleased(KeyEvent event) {
        if (ui.webActive() && web.browser != null) web.browser.onKeyReleased(event);
        return true;
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        if (!pointerOnPhone && minecraft.hasSingleplayerServer()) return true;
        if (ui.webActive()) {
            if (web.browser != null) web.browser.onCharTyped(event);
        } else {
            ui.type(new String(Character.toChars(event.codepoint())));
        }
        return true;
    }

    @Override
    public void drawWeb(Canvas c, String url, int x, int y, int w, int h) {
        c.fill(x, y, x + w, y + h, 0xFF000000);
        String status = web.draw(((McCanvas) c).g(), url, x, y, w, h,
            (int) Math.round(w * density()), (int) Math.round(h * density()));
        if (status != null) c.centered(c.trim(status, w - 6), x + w / 2, y + h / 2, 0xFFFFFFFF);
    }

    @Override
    public void reloadWeb() { web.close(); }

    @Override
    public void closeWeb() { web.close(); }

    @Override
    public void removed() {
        for (KeyMapping mapping : moveKeys()) mapping.setDown(false);
        web.close();
        ConfigStore.save();
    }

    @Override
    public boolean isPauseScreen() { return false; }

    @Override
    public void closePhone() { ui.requestClose(); }

    @Override
    public String clipboard() { return minecraft.keyboardHandler.getClipboard(); }

    @Override
    public long worldDayTime() { return minecraft.level == null ? -1 : minecraft.level.getDayTime(); }
}
