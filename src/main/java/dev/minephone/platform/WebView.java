package dev.minephone.platform;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTextureView;
import net.dimaskama.mcef.api.MCEFApi;
import net.dimaskama.mcef.api.MCEFBrowser;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.Identifier;

/** One in-game Chromium page (MCEF Modern), alive only while its app is on screen. */
final class WebView {
    private static final Identifier ID = Identifier.fromNamespaceAndPath("minephone", "browser");

    /** Lets the GUI draw the browser's texture. The browser owns and frees it. */
    private static final class Frame extends AbstractTexture {
        void use(GpuTextureView view) {
            this.textureView = view;
            this.sampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
        }

        @Override
        public void close() {}
    }

    private static MCEFApi.Initialization initialization;
    private static Frame frame;

    MCEFBrowser browser;
    private String url;
    private int pixelWidth, pixelHeight;

    /** Draws the page and returns a status message, or null once the page is visible. */
    String draw(GuiGraphics g, String wanted, int x, int y, int w, int h, int width, int height) {
        if (initialization == null) initialization = MCEFApi.initialize();
        if (initialization.getFuture().isCompletedExceptionally()) return "Browser failed";
        if (!initialization.isDone()) return "Setting up: " + initialization.getStage().name();
        if (browser == null || !wanted.equals(url)) {
            close();
            browser = MCEFApi.getInstance().createBrowser(wanted, false);
            url = wanted;
            browser.setFocus(true);
        }
        if (width != pixelWidth || height != pixelHeight) {
            pixelWidth = width;
            pixelHeight = height;
            browser.resize(width, height);
        }
        GpuTextureView view = browser.getTextureView();
        if (view == null) return "Loading...";
        if (frame == null) {
            frame = new Frame();
            frame.use(view);
            Minecraft.getInstance().getTextureManager().register(ID, frame);
        }
        frame.use(view);
        g.blit(RenderPipelines.GUI_TEXTURED, ID, x, y, 0f, 0f, w, h, w, h);
        return null;
    }

    void close() {
        if (browser != null) browser.close();
        browser = null;
        pixelWidth = pixelHeight = 0;
    }
}
