package de.patcchy.essentials;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import java.util.*;
import java.util.function.*;

/** Ein Fenster: links die Module, rechts direkt die Einstellungen. */
public class MenuScreen extends UiScreen {
    public static boolean drawingIcons;
    private static int selected;

    private static final String[] NAMES = {"Mace Effects", "Totem Pop", "Item Scale", "Old Attack", "Block Outline", "Kill Effects", "HUD"};
    private static final Item[] ICONS = {Items.MACE, Items.TOTEM_OF_UNDYING, Items.DIAMOND, Items.DIAMOND_SWORD,
            Items.GRASS_BLOCK, Items.TRIDENT, Items.COMPASS};
    private static final String[] ON_FIELD = {"maze", "totem", "itemScale", "oldAttack", "blockOutline", "killFx", "hud"};
    private static final String[][] FIELDS = {
            {"maceOnly", "maceSound", "mazeHue", "mazeSat", "mazeRadius", "mazeStyle"},
            {"totemParticles", "totemOutline", "popCounter", "totemHue", "totemSat", "outlineHue", "outlineSat", "outlineSeconds", "outlineWidth"},
            {"guiScale", "groundScale", "guiItems", "groundItems"},
            {"noDip", "swingWhileUsing"},
            {"blockHue", "blockSat", "blockWidth", "blockAlpha"},
            {"killSound", "killHue", "killSat", "killStyle"},
            {"hudFps", "hudPing", "hudCoords", "hudTotems", "hudArmor", "hudRight"}};
    private static final float[][] COLORS = {{0, 0}, {0, 1}, {28, 1}, {52, 1}, {120, 1}, {180, 1}, {220, 1}, {275, 1}, {320, 1}, {-1, 1}};
    private static final int W = 440, H = 270, SIDE = 134, RW = W - SIDE - 16, ROW = 23;

    private enum Type { SLIDER, COLOR, CHOICE, FLAG }
    private interface Value { String text(); float frac(); void set(float f); }
    private record Row(Type type, String label, Value value, BiConsumer<Float, Float> pick, IntSupplier current) {}

    private final List<Row> rows = new ArrayList<>();
    private int dragging = -1;

    public MenuScreen() {
        super("patcchy's Essentials");
        build();
    }

    private void build() {
        rows.clear();
        dragging = -1;
        Config c = Config.get;
        switch (selected) {
            case 0 -> {
                flag("Nur mit Mace", () -> c.maceOnly, v -> c.maceOnly = v);
                flag("Sound", () -> c.maceSound, v -> c.maceSound = v);
                choice("Animation", Effects.MAZE, () -> c.mazeStyle, v -> c.mazeStyle = v);
                color("Farbe", () -> c.mazeHue, v -> c.mazeHue = v, () -> c.mazeSat, v -> c.mazeSat = v);
                slider("Radius", 1, 5, () -> c.mazeRadius, v -> c.mazeRadius = v);
            }
            case 1 -> {
                flag("Partikel", () -> c.totemParticles, v -> c.totemParticles = v);
                color("Partikelfarbe", () -> c.totemHue, v -> c.totemHue = v, () -> c.totemSat, v -> c.totemSat = v);
                flag("Outline", () -> c.totemOutline, v -> c.totemOutline = v);
                color("Outline-Farbe", () -> c.outlineHue, v -> c.outlineHue = v, () -> c.outlineSat, v -> c.outlineSat = v);
                slider("Dauer (s)", 1, 10, () -> c.outlineSeconds, v -> c.outlineSeconds = v);
                slider("Dicke", 1, 8, () -> c.outlineWidth, v -> c.outlineWidth = v);
                flag("Pop-Zähler", () -> c.popCounter, v -> c.popCounter = v);
            }
            case 2 -> {
                slider("Alle: Inventar", 0.5f, 2, () -> c.guiScale, v -> c.guiScale = v);
                slider("Alle: Boden", 0.5f, 4, () -> c.groundScale, v -> c.groundScale = v);
                var player = net.minecraft.client.MinecraftClient.getInstance().player;
                if (player != null && !player.getMainHandStack().isEmpty()) {
                    String id = net.minecraft.registry.Registries.ITEM.getId(player.getMainHandStack().getItem()).toString();
                    slider("Hand: Inventar", 0.5f, 2, () -> c.guiItems.getOrDefault(id, 1f), v -> c.guiItems.put(id, v));
                    slider("Hand: Boden", 0.5f, 4, () -> c.groundItems.getOrDefault(id, 1f), v -> c.groundItems.put(id, v));
                }
            }
            case 3 -> {
                flag("Kein Hand-Absenken", () -> c.noDip, v -> c.noDip = v);
                flag("Schlagen beim Essen", () -> c.swingWhileUsing, v -> c.swingWhileUsing = v);
            }
            case 4 -> {
                color("Farbe", () -> c.blockHue, v -> c.blockHue = v, () -> c.blockSat, v -> c.blockSat = v);
                slider("Dicke", 1, 10, () -> c.blockWidth, v -> c.blockWidth = v);
                slider("Deckkraft", 0.1f, 1, () -> c.blockAlpha, v -> c.blockAlpha = v);
            }
            case 5 -> {
                flag("Sound", () -> c.killSound, v -> c.killSound = v);
                choice("Effekt", Effects.KILL, () -> c.killStyle, v -> c.killStyle = v);
                color("Farbe", () -> c.killHue, v -> c.killHue = v, () -> c.killSat, v -> c.killSat = v);
            }
            default -> {
                flag("FPS", () -> c.hudFps, v -> c.hudFps = v);
                flag("Ping", () -> c.hudPing, v -> c.hudPing = v);
                flag("Koordinaten", () -> c.hudCoords, v -> c.hudCoords = v);
                flag("Totem-Anzahl", () -> c.hudTotems, v -> c.hudTotems = v);
                flag("Rüstungs-Haltbarkeit", () -> c.hudArmor, v -> c.hudArmor = v);
                flag("Rechts anzeigen", () -> c.hudRight, v -> c.hudRight = v);
            }
        }
    }

    private void slider(String label, float min, float max, Supplier<Float> get, Consumer<Float> set) {
        rows.add(new Row(Type.SLIDER, label, new Value() {
            public String text() { return String.format("%.2f", get.get()); }
            public float frac() { return (get.get() - min) / (max - min); }
            public void set(float f) { set.accept(Math.round((min + f * (max - min)) * 20) / 20f); }
        }, null, null));
    }

    private void color(String label, Supplier<Float> hue, Consumer<Float> setHue, Supplier<Float> sat, Consumer<Float> setSat) {
        rows.add(new Row(Type.COLOR, label, null, (h, s) -> { setHue.accept(h); setSat.accept(s); }, () -> {
            for (int k = 0; k < COLORS.length; k++)
                if (Math.abs(COLORS[k][0] - hue.get()) < 1 && Math.abs(COLORS[k][1] - sat.get()) < 0.1f) return k;
            return -1;
        }));
    }

    private void choice(String label, String[] names, Supplier<Float> get, Consumer<Float> set) {
        rows.add(new Row(Type.CHOICE, label, new Value() {
            public String text() { return names[Math.floorMod((int) (float) get.get(), names.length)]; }
            public float frac() { return 0; }
            public void set(float step) { set.accept((float) Math.floorMod((int) (get.get() + step), names.length)); }
        }, null, null));
    }

    private void flag(String label, BooleanSupplier get, Consumer<Boolean> set) {
        rows.add(new Row(Type.FLAG, label, new Value() {
            public String text() { return ""; }
            public float frac() { return get.getAsBoolean() ? 1 : 0; }
            public void set(float f) { set.accept(f >= 0.5f); }
        }, null, null));
    }

    private static Object read(String name, Config from) {
        try { return Config.class.getField(name).get(from); }
        catch (ReflectiveOperationException e) { throw new IllegalStateException(e); }
    }

    private static void write(String name, Object value) {
        try { Config.class.getField(name).set(Config.get, value); }
        catch (ReflectiveOperationException e) { throw new IllegalStateException(e); }
    }

    private static boolean on(int i) { return (Boolean) read(ON_FIELD[i], Config.get); }

    private int left() { return vw / 2 - W / 2; }
    private int top() { return vh / 2 - H / 2; }
    private int sideY(int i) { return top() + 34 + i * 32; }
    private int rx() { return left() + SIDE + 8; }
    private int rowY(int i) { return top() + 36 + i * ROW; }
    private int buttonY() { return top() + H - 28; }
    private boolean canTest() { return selected == 0 || selected == 5; }

    @Override
    protected int panelHeight() { return H; }

    @Override
    protected void draw(DrawContext ctx, int mx, int my) {
        int x = left(), y = top(), rx = rx();
        box(ctx, x, y, W, H, BG);
        box(ctx, x + 4, y + 4, SIDE - 4, H - 8, 0xFF0B0B10);
        text(ctx, "patcchy's", x + 12, y + 11, ACCENT);
        text(ctx, "Essentials", x + 12, y + 21, GRAY);
        for (int i = 0; i < NAMES.length; i++) {
            int sy = sideY(i);
            if (i == selected) box(ctx, x + 8, sy, SIDE - 12, 29, HOVER);
            else if (in(mx, my, x + 8, sy, SIDE - 12, 29)) box(ctx, x + 8, sy, SIDE - 12, 29, CARD);
            if (i == selected) ctx.fill(x + 8, sy + 6, x + 10, sy + 23, ACCENT);
            drawingIcons = true;
            ctx.drawItem(new ItemStack(ICONS[i]), x + 14, sy + 6);
            drawingIcons = false;
            text(ctx, textRenderer.trimToWidth(NAMES[i], 62), x + 34, sy + 11, on(i) ? WHITE : GRAY);
            box(ctx, x + SIDE - 20, sy + 11, 8, 8, on(i) ? 0xFF3DDC84 : OFF);
        }

        text(ctx, NAMES[selected], rx + 2, y + 15, WHITE);
        toggle(ctx, rx + RW - 30, y + 11, on(selected));
        for (int i = 0; i < rows.size(); i++) {
            Row r = rows.get(i);
            int ry = rowY(i), cx = rx + 116;
            box(ctx, rx, ry, RW, ROW - 2, in(mx, my, rx, ry, RW, ROW - 2) ? HOVER : CARD);
            text(ctx, textRenderer.trimToWidth(r.label(), 108), rx + 8, ry + 7, WHITE);
            switch (r.type()) {
                case FLAG -> toggle(ctx, rx + RW - 34, ry + 3, r.value().frac() > 0);
                case SLIDER -> {
                    int knob = cx + (int) (Math.max(0, Math.min(1, r.value().frac())) * 130);
                    box(ctx, cx, ry + 8, 136, 5, OFF);
                    ctx.fill(cx, ry + 9, knob, ry + 12, ACCENT);
                    box(ctx, knob, ry + 4, 7, 13, WHITE);
                    text(ctx, r.value().text(), rx + RW - 28, ry + 7, GRAY);
                }
                case CHOICE -> {
                    box(ctx, cx, ry + 2, 20, 17, OFF);
                    box(ctx, rx + RW - 26, ry + 2, 20, 17, OFF);
                    centered(ctx, "<", cx + 10, ry + 7, WHITE);
                    centered(ctx, ">", rx + RW - 16, ry + 7, WHITE);
                    centered(ctx, r.value().text(), (cx + rx + RW - 6) / 2, ry + 7, WHITE);
                }
                case COLOR -> {
                    for (int k = 0; k < COLORS.length; k++) {
                        int sx = cx + k * 17;
                        if (k == r.current().getAsInt()) box(ctx, sx - 1, ry + 1, 16, 19, WHITE);
                        box(ctx, sx, ry + 3, 14, 15, 0xFF000000 | Config.rgb(COLORS[k][0], COLORS[k][1]));
                    }
                }
            }
        }
        button(ctx, mx, my, rx, "Standard");
        if (canTest()) button(ctx, mx, my, rx + 98, "Testen");
        button(ctx, mx, my, rx + RW - 92, "Fertig");
    }

    private void button(DrawContext ctx, int mx, int my, int bx, String label) {
        box(ctx, bx, buttonY(), 92, 20, in(mx, my, bx, buttonY(), 92, 20) ? ACCENT : OFF);
        centered(ctx, label, bx + 46, buttonY() + 6, WHITE);
    }

    @Override
    protected boolean press(double mx, double my, int button) {
        dragging = -1;
        int rx = rx();
        for (int i = 0; i < NAMES.length; i++) {
            if (!in(mx, my, left() + 8, sideY(i), SIDE - 12, 29)) continue;
            // Punkt anklicken oder Rechtsklick = an/aus
            if (button == 1 || mx >= left() + SIDE - 24) write(ON_FIELD[i], !on(i));
            else selected = i;
            Config.save();
            build();
            return true;
        }
        if (in(mx, my, rx + RW - 34, top() + 8, 36, 20)) {
            write(ON_FIELD[selected], !on(selected));
            Config.save();
            return true;
        }
        if (in(mx, my, rx, buttonY(), 92, 20)) {
            Config defaults = new Config();
            for (String name : FIELDS[selected]) write(name, read(name, defaults));
            build();
            return true;
        }
        if (canTest() && in(mx, my, rx + 98, buttonY(), 92, 20)) {
            Config.save();
            client.setScreen(null);
            Effects.preview(selected);
            return true;
        }
        if (in(mx, my, rx + RW - 92, buttonY(), 92, 20)) {
            Config.save();
            client.setScreen(null);
            return true;
        }
        for (int i = 0; i < rows.size(); i++) {
            if (!in(mx, my, rx, rowY(i), RW, ROW - 2)) continue;
            Row r = rows.get(i);
            int cx = rx + 116;
            switch (r.type()) {
                case FLAG -> r.value().set(1 - r.value().frac());
                case SLIDER -> { if (mx >= cx - 4) { dragging = i; drag(mx); } }
                case CHOICE -> { if (mx >= cx) r.value().set(mx < cx + 75 ? -1 : 1); }
                case COLOR -> {
                    int k = (int) Math.floor((mx - cx) / 17);
                    if (k >= 0 && k < COLORS.length) r.pick().accept(COLORS[k][0], COLORS[k][1]);
                }
            }
            return true;
        }
        return false;
    }

    @Override
    protected void drag(double mx) {
        if (dragging >= 0) rows.get(dragging).value().set((float) Math.max(0, Math.min(1, (mx - rx() - 119) / 130)));
    }

    @Override
    public void close() {
        Config.save();
        super.close();
    }
}
