package de.patcchy.essentials;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;

/** Gemeinsames Design. Passt sich jeder GUI-Skalierung an. */
public abstract class UiScreen extends Screen {
    static final int BG = 0xF0111118, CARD = 0xFF1B1B25, HOVER = 0xFF262634, ACCENT = 0xFF8B5CF6,
            WHITE = 0xFFFFFFFF, GRAY = 0xFF9494A6, OFF = 0xFF45455A;
    private float scale = 1;
    protected int vw, vh;

    protected UiScreen(String title) { super(Text.literal(title)); }

    protected abstract int panelHeight();
    protected abstract void draw(DrawContext ctx, int mx, int my);
    protected abstract boolean press(double mx, double my, int button);
    protected void drag(double mx) {}

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        scale = Math.min(1f, Math.min(width / 450f, height / (panelHeight() + 12f)));
        vw = (int) (width / scale);
        vh = (int) (height / scale);
        var m = ctx.getMatrices();
        m.pushMatrix();
        m.scale(scale, scale);
        draw(ctx, (int) (mouseX / scale), (int) (mouseY / scale));
        m.popMatrix();
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        return press(click.x() / scale, click.y() / scale, click.button());
    }

    @Override
    public boolean mouseDragged(Click click, double dx, double dy) {
        drag(click.x() / scale);
        return true;
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (Essentials.openKey.matchesKey(input)) {
            Config.save();
            client.setScreen(null);
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public boolean shouldPause() { return false; }

    static boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    /** Rechteck mit abgerundeten Ecken. */
    static void box(DrawContext ctx, int x, int y, int w, int h, int color) {
        ctx.fill(x + 3, y, x + w - 3, y + 1, color);
        ctx.fill(x + 1, y + 1, x + w - 1, y + 3, color);
        ctx.fill(x, y + 3, x + w, y + h - 3, color);
        ctx.fill(x + 1, y + h - 3, x + w - 1, y + h - 1, color);
        ctx.fill(x + 3, y + h - 1, x + w - 3, y + h, color);
    }

    static void toggle(DrawContext ctx, int x, int y, boolean on) {
        box(ctx, x, y, 28, 14, on ? ACCENT : OFF);
        box(ctx, on ? x + 16 : x + 2, y + 2, 10, 10, WHITE);
    }

    protected void text(DrawContext ctx, String s, int x, int y, int color) {
        ctx.drawTextWithShadow(textRenderer, s, x, y, color);
    }

    protected void centered(DrawContext ctx, String s, int x, int y, int color) {
        ctx.drawCenteredTextWithShadow(textRenderer, s, x, y, color);
    }
}
