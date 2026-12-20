package pl.utility;

import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.math.Vec3d;

public class Freecam {
    public static boolean active = false;
    private static Vec3d pos = Vec3d.ZERO, prev = Vec3d.ZERO;

    public static Vec3d lerped(float td) {
        return prev.lerp(pos, td);
    }

    public static void tick(MinecraftClient mc) {
        if (mc.player == null) {
            active = false;
            return;
        }
        if (Config.freecam && !active) {
            active = true;
            Vec3d c = mc.gameRenderer.getCamera().getPos();
            pos = c;
            prev = c;
        } else if (!Config.freecam && active) {
            active = false;
        }
        if (!active) return;

        prev = pos;
        if (mc.currentScreen != null) return;
        Vec3d f = Vec3d.fromPolar(mc.player.getPitch(), mc.player.getYaw());
        Vec3d r = f.crossProduct(new Vec3d(0, 1, 0)).normalize();
        long h = mc.getWindow().getHandle();
        Vec3d mv = Vec3d.ZERO;
        if (down(h, mc.options.forwardKey)) mv = mv.add(f);
        if (down(h, mc.options.backKey)) mv = mv.subtract(f);
        if (down(h, mc.options.rightKey)) mv = mv.add(r);
        if (down(h, mc.options.leftKey)) mv = mv.subtract(r);
        if (down(h, mc.options.jumpKey)) mv = mv.add(0, 1, 0);
        if (down(h, mc.options.sneakKey)) mv = mv.add(0, -1, 0);
        pos = pos.add(mv.multiply(Config.freecamSpeed));
    }

    private static boolean down(long handle, KeyBinding k) {
        return InputUtil.isKeyPressed(handle, KeyBindingHelper.getBoundKeyOf(k).getCode());
    }
}
