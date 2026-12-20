package pl.utility;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

/** Ustawienia modulu otwierane prawym klikiem w menu. */
public class ModuleSettingsScreen extends Screen {
    private static final int[] ALPHAS = {20, 35, 50, 70};
    private static final float[] THICKNESS = {0.5f, 0.75f, 1f, 2f, 3f, 4f, 5f};
    private static final double[] FREECAM_SPEEDS = {0.2, 0.4, 0.6, 1.0, 1.5, 2.0, 3.0};

    private final Screen parent;
    private final String id;
    private int row = 0;

    public ModuleSettingsScreen(Screen parent, String id) {
        super(Text.literal(id + " settings"));
        this.parent = parent;
        this.id = id;
    }

    private boolean wide() {
        return id.equals("AimAssist"); // duzo opcji = dwie kolumny
    }

    private int[] nextPos() {
        int[] pos = wide()
                ? new int[]{width / 2 - 155 + (row % 2) * 160, height / 2 - 62 + (row / 2) * 25}
                : new int[]{width / 2 - 75, height / 2 - 50 + row * 25};
        row++;
        return pos;
    }

    private void btn(Supplier<Text> label, Runnable action) {
        int[] pos = nextPos();
        addDrawableChild(ButtonWidget.builder(label.get(), b -> {
            action.run();
            b.setMessage(label.get());
        }).dimensions(pos[0], pos[1], 150, 20).build());
    }

    private void slider(String name, double min, double max, int decimals,
                        java.util.function.DoubleSupplier get, java.util.function.DoubleConsumer set) {
        int[] pos = nextPos();
        addDrawableChild(new SliderWidget(pos[0], pos[1], 150, 20, Text.empty(), (get.getAsDouble() - min) / (max - min)) {
            {
                updateMessage();
            }

            private double current() {
                return min + this.value * (max - min);
            }

            @Override
            protected void updateMessage() {
                setMessage(Text.literal(name + ": " + String.format(java.util.Locale.ROOT, "%." + decimals + "f", current())));
            }

            @Override
            protected void applyValue() {
                set.accept(current());
            }
        });
    }

    private void toggle(String name, java.util.function.BooleanSupplier get, java.util.function.Consumer<Boolean> set) {
        btn(() -> onOff(name, get.getAsBoolean()), () -> set.accept(!get.getAsBoolean()));
    }

    private void choice(String name, String[] options, java.util.function.IntSupplier get, IntConsumer set) {
        btn(() -> Text.literal(name + ": " + options[get.getAsInt()]), () -> set.accept((get.getAsInt() + 1) % options.length));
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

    private static String thicknessText(float t) {
        return t < 1f ? String.format(java.util.Locale.ROOT, "%.2f", t) : String.valueOf((int) t);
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
                btn(() -> Text.literal("Target: " + new String[]{"Feet", "Middle", "Head"}[Config.tracersTarget]),
                        () -> Config.tracersTarget = (Config.tracersTarget + 1) % 3);
                colorBtn(() -> Config.tracersColor, v -> Config.tracersColor = v);
                btn(() -> Text.literal("Thickness: " + thicknessText(Config.tracersThickness)), () -> {
                    int cur = 2;
                    for (int i = 0; i < THICKNESS.length; i++) if (THICKNESS[i] == Config.tracersThickness) cur = i;
                    Config.tracersThickness = THICKNESS[(cur + 1) % THICKNESS.length];
                });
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
            case "AimAssist" -> {
                toggle("Players", () -> Config.aimPlayers, v -> Config.aimPlayers = v);
                toggle("Mobs", () -> Config.aimMobs, v -> Config.aimMobs = v);
                choice("Aim mode", new String[]{"Simple", "Smooth"}, () -> Config.aimMode, v -> Config.aimMode = v);
                slider("Speed 1", 1, 100, 1, () -> Config.aimSpeed1, v -> Config.aimSpeed1 = (float) v);
                slider("Speed 2", 1, 100, 1, () -> Config.aimSpeed2, v -> Config.aimSpeed2 = (float) v);
                toggle("Prediction", () -> Config.aimPrediction, v -> Config.aimPrediction = v);
                slider("Distance", 1, 6, 2, () -> Config.aimDistance, v -> Config.aimDistance = v);
                choice("Aim position", new String[]{"Feet", "Center", "Head"}, () -> Config.aimPosition, v -> Config.aimPosition = v);
                toggle("Only weapon", () -> Config.aimOnlyWeapon, v -> Config.aimOnlyWeapon = v);
                choice("Priority", new String[]{"Distance", "Health", "Angle"}, () -> Config.aimPriority, v -> Config.aimPriority = v);
                toggle("Vertical aim", () -> Config.aimVertical, v -> Config.aimVertical = v);
            }
            default -> { }
        }
        if (wide()) {
            if (row % 2 == 1) row++;
            addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close())
                    .dimensions(width / 2 - 75, height / 2 - 62 + (row / 2) * 25, 150, 20).build());
        } else {
            btn(() -> Text.literal("Done"), this::close);
        }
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
