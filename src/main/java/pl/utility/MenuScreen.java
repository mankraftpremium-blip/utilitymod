package pl.utility;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

public class MenuScreen extends Screen {
    private int idx = 0;
    private ButtonWidget hudBtn;

    public MenuScreen() {
        super(Text.literal("Utility"));
    }

    @Override
    protected void init() {
        idx = 0;
        add("Fullbright", () -> Config.fullbright, v -> Config.fullbright = v);
        add("Tracers", () -> Config.tracers, v -> Config.tracers = v);
        add("NoPush", () -> Config.noPush, v -> Config.noPush = v);
        add("Chams", () -> Config.chams, v -> Config.chams = v);
        add("ESP Player", () -> Config.espPlayer, v -> Config.espPlayer = v);
        add("ESP Item", () -> Config.espItem, v -> Config.espItem = v);
        add("LogoutSpots", () -> Config.logoutSpots, v -> Config.logoutSpots = v);
        add("Pearl Trajectory", () -> Config.pearlTraj, v -> Config.pearlTraj = v);
        hudBtn = add("HUD  (prawy klik = ustawienia)", () -> Config.hud, v -> Config.hud = v);
        add("Sprint", () -> Config.sprint, v -> Config.sprint = v);
        add("FastPlace", () -> Config.fastPlace, v -> Config.fastPlace = v);
        add("NoJumpDelay", () -> Config.noJumpDelay, v -> Config.noJumpDelay = v);
        add("Freecam", () -> Config.freecam, v -> Config.freecam = v);
        add("Freecam CancelMove", () -> Config.freecamCancelMove, v -> Config.freecamCancelMove = v);
    }

    private ButtonWidget add(String name, BooleanSupplier get, Consumer<Boolean> set) {
        int w = 150, h = 20;
        int col = idx % 2, row = idx / 2;
        int x = width / 2 - 155 + col * 160;
        int y = height / 2 - 80 + row * 25;
        idx++;
        ButtonWidget btn = ButtonWidget.builder(label(name, get.getAsBoolean()), b -> {
            set.accept(!get.getAsBoolean());
            b.setMessage(label(name, get.getAsBoolean()));
        }).dimensions(x, y, w, h).build();
        addDrawableChild(btn);
        return btn;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 1 && hudBtn != null && hudBtn.isMouseOver(mouseX, mouseY)) {
            client.setScreen(new HudSettingsScreen(this));
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private Text label(String name, boolean on) {
        return Text.literal(name.replace("  (prawy klik = ustawienia)", "") + ": " + (on ? "\u00a7aON" : "\u00a7cOFF"));
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, "Utility", width / 2, height / 2 - 100, 0xFFFFFF);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_RIGHT_SHIFT) {
            close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
