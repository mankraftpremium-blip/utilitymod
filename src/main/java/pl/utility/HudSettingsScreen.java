package pl.utility;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class HudSettingsScreen extends Screen {
    private static final int[] COLORS = {0xFFFFFF, 0xFF5555, 0x55FF55, 0x5555FF, 0xFFFF55, 0x55FFFF, 0xFF55FF, 0xFFAA00};
    private static final String[] NAMES = {"White", "Red", "Green", "Blue", "Yellow", "Cyan", "Magenta", "Orange"};
    private static final float[] SCALES = {0.75f, 1.0f, 1.25f, 1.5f, 2.0f};

    private final Screen parent;
    private boolean dragging = false;

    public HudSettingsScreen(Screen parent) {
        super(Text.literal("HUD settings"));
        this.parent = parent;
    }

    private static String colorName() {
        for (int i = 0; i < COLORS.length; i++) if (COLORS[i] == Config.hudColor) return NAMES[i];
        return "Custom";
    }

    @Override
    protected void init() {
        int w = 150, h = 20;
        int xl = width / 2 - 155, xr = width / 2 + 5, y = height / 2 - 45;

        addDrawableChild(ButtonWidget.builder(Text.literal("Color: " + colorName()), b -> {
            int cur = 0;
            for (int i = 0; i < COLORS.length; i++) if (COLORS[i] == Config.hudColor) cur = i;
            Config.hudColor = COLORS[(cur + 1) % COLORS.length];
            b.setMessage(Text.literal("Color: " + colorName()));
        }).dimensions(xl, y, w, h).build());

        addDrawableChild(ButtonWidget.builder(onOff("Per-module colors", Config.hudPerModule), b -> {
            Config.hudPerModule = !Config.hudPerModule;
            b.setMessage(onOff("Per-module colors", Config.hudPerModule));
        }).dimensions(xr, y, w, h).build());

        addDrawableChild(ButtonWidget.builder(onOff("Rainbow", Config.hudRainbow), b -> {
            Config.hudRainbow = !Config.hudRainbow;
            b.setMessage(onOff("Rainbow", Config.hudRainbow));
        }).dimensions(xl, y + 25, w, h).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Module colors..."),
                b -> client.setScreen(new ModuleColorScreen(this)))
                .dimensions(xr, y + 25, w, h).build());

        addDrawableChild(ButtonWidget.builder(onOff("Shadow", Config.hudShadow), b -> {
            Config.hudShadow = !Config.hudShadow;
            b.setMessage(onOff("Shadow", Config.hudShadow));
        }).dimensions(xl, y + 50, w, h).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Align: " + (Config.hudRight ? "Right" : "Left")), b -> {
            Config.hudRight = !Config.hudRight;
            b.setMessage(Text.literal("Align: " + (Config.hudRight ? "Right" : "Left")));
        }).dimensions(xr, y + 50, w, h).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Scale: " + Config.hudScale), b -> {
            int cur = 1;
            for (int i = 0; i < SCALES.length; i++) if (SCALES[i] == Config.hudScale) cur = i;
            Config.hudScale = SCALES[(cur + 1) % SCALES.length];
            b.setMessage(Text.literal("Scale: " + Config.hudScale));
        }).dimensions(xl, y + 75, w, h).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Reset position"), b -> {
            Config.hudX = Config.hudRight ? Math.max(0, width - HudRenderer.lastW - 4) : 4;
            Config.hudY = 4;
        }).dimensions(xr, y + 75, w, h).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close())
                .dimensions(width / 2 - 75, y + 105, w, h).build());
    }

    private Text onOff(String name, boolean on) {
        return Text.literal(name + ": " + (on ? "\u00a7aON" : "\u00a7cOFF"));
    }

    // bez rozmycia tla, zeby lista modulow byla dobrze widoczna podczas przesuwania
    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, "HUD - przeciagnij liste lewym przyciskiem myszy",
                width / 2, height / 2 - 70, 0xFFFFFF);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (super.mouseClicked(mx, my, button)) return true;
        if (button == 0 && mx >= Config.hudX && mx <= Config.hudX + HudRenderer.lastW
                && my >= Config.hudY && my <= Config.hudY + HudRenderer.lastH) {
            dragging = true;
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (dragging && button == 0) {
            Config.hudX = Math.max(0, Math.min(width - 10, Config.hudX + dx));
            Config.hudY = Math.max(0, Math.min(height - 10, Config.hudY + dy));
            return true;
        }
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        dragging = false;
        return super.mouseReleased(mx, my, button);
    }

    @Override
    public void close() {
        client.setScreen(parent);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
