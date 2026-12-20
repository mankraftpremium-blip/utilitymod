package pl.utility;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

/** Ustawienia modulu otwierane prawym klikiem w menu. */
public class ModuleSettingsScreen extends Screen {
    private static final int[] ALPHAS = {20, 35, 50, 70};
    private static final double[] FREECAM_SPEEDS = {0.2, 0.4, 0.6, 1.0, 1.5, 2.0, 3.0};

    private final Screen parent;
    private final String id;
    private int row = 0;

    public ModuleSettingsScreen(Screen parent, String id) {
        super(Text.literal(id + " settings"));
        this.parent = parent;
        this.id = id;
    }

    private void btn(Supplier<Text> label, Runnable action) {
        int y = height / 2 - 50 + row * 25;
        row++;
        addDrawableChild(ButtonWidget.builder(label.get(), b -> {
            action.run();
            b.setMessage(label.get());
        }).dimensions(width / 2 - 75, y, 150, 20).build());
    }

    private void colorBtn(IntSupplier get, IntConsumer set) {
        btn(() -> {
            int i = paletteIndex(get.getAsInt());
            return Text.literal("Color: " + Config.PALETTE_NAMES[i]).styled(s -> s.withColor(Config.PALETTE[i]));
        }, () -> set.accept(Config.PALETTE[(paletteIndex(get.getAsInt()) + 1) % Config.PALETTE.length]));
    }

    private void alphaBtn(IntSupplier get, IntConsumer set) {
        btn(() -> Text.literal("Fill opacity: " + get.getAsInt() + "%"), () -> {
            int cur = 0;
            for (int i = 0; i < ALPHAS.length; i++) if (ALPHAS[i] == get.getAsInt()) cur = i;
            set.accept(ALPHAS[(cur + 1) % ALPHAS.length]);
        });
    }

    private void styleBtn(java.util.function.BooleanSupplier get, java.util.function.Consumer<Boolean> set) {
        btn(() -> Text.literal("Style: " + (get.getAsBoolean() ? "3D box" : "2D box")), () -> set.accept(!get.getAsBoolean()));
    }

    private static int paletteIndex(int rgb) {
        for (int i = 0; i < Config.PALETTE.length; i++) if (Config.PALETTE[i] == rgb) return i;
        return 0;
    }

    private static Text onOff(String name, boolean on) {
        return Text.literal(name + ": " + (on ? "\u00a7aON" : "\u00a7cOFF"));
    }

    @Override
    protected void init() {
        row = 0;
        switch (id) {
            case "Tracers" -> {
                colorBtn(() -> Config.tracersColor, v -> Config.tracersColor = v);
                btn(() -> Text.literal("Thickness: " + Config.tracersThickness),
                        () -> Config.tracersThickness = Config.tracersThickness % 5 + 1);
            }
            case "ESP Player" -> {
                styleBtn(() -> Config.espPlayer3d, v -> Config.espPlayer3d = v);
                colorBtn(() -> Config.espPlayerColor, v -> Config.espPlayerColor = v);
                alphaBtn(() -> Config.espPlayerAlpha, v -> Config.espPlayerAlpha = v);
            }
            case "ESP Item" -> {
                styleBtn(() -> Config.espItem3d, v -> Config.espItem3d = v);
                colorBtn(() -> Config.espItemColor, v -> Config.espItemColor = v);
                alphaBtn(() -> Config.espItemAlpha, v -> Config.espItemAlpha = v);
            }
            case "FastPlace" -> btn(() -> Text.literal("Cooldown: " + Config.fastPlaceCooldown + " ticks"),
                    () -> Config.fastPlaceCooldown = (Config.fastPlaceCooldown + 1) % 5);
            case "Freecam" -> {
                btn(() -> onOff("Cancel move", Config.freecamCancelMove),
                        () -> Config.freecamCancelMove = !Config.freecamCancelMove);
                btn(() -> Text.literal("Speed: " + Config.freecamSpeed), () -> {
                    int cur = 0;
                    for (int i = 0; i < FREECAM_SPEEDS.length; i++)
                        if (Math.abs(FREECAM_SPEEDS[i] - Config.freecamSpeed) < 1e-6) cur = i;
                    Config.freecamSpeed = FREECAM_SPEEDS[(cur + 1) % FREECAM_SPEEDS.length];
                });
            }
            default -> { }
        }
        btn(() -> Text.literal("Done"), this::close);
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, id + " - ustawienia", width / 2, height / 2 - 75, 0xFFFFFF);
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
