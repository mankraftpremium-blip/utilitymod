package pl.utility;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

public class MenuScreen extends Screen {
    public MenuScreen() {
        super(Text.literal("Utility"));
    }

    @Override
    protected void init() {
        int w = 160, h = 20, x = width / 2 - w / 2, y = height / 2 - 35;
        toggle("Nametags", x, y, w, h, () -> Config.nametags, v -> Config.nametags = v);
        toggle("Tracers", x, y + 25, w, h, () -> Config.tracers, v -> Config.tracers = v);
        toggle("NoPush", x, y + 50, w, h, () -> Config.noPush, v -> Config.noPush = v);
    }

    private void toggle(String name, int x, int y, int w, int h, BooleanSupplier get, Consumer<Boolean> set) {
        ButtonWidget[] ref = new ButtonWidget[1];
        ref[0] = ButtonWidget.builder(label(name, get.getAsBoolean()), b -> {
            set.accept(!get.getAsBoolean());
            b.setMessage(label(name, get.getAsBoolean()));
        }).dimensions(x, y, w, h).build();
        addDrawableChild(ref[0]);
    }

    private Text label(String name, boolean on) {
        return Text.literal(name + ": " + (on ? "\u00a7aON" : "\u00a7cOFF"));
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, "Utility", width / 2, height / 2 - 55, 0xFFFFFF);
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
