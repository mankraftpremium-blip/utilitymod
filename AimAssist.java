package pl.utility;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.util.Random;

public class AimAssist {
    private static final Random RND = new Random();
    private static long lastNs = 0;

    /** Wywolywane co klatke (WorldRenderEvents.START) - dzieki temu celowanie jest plynne. */
    public static void frame(MinecraftClient mc) {
        long now = System.nanoTime();
        double dt = lastNs == 0 ? 0.016 : (now - lastNs) / 1e9;
        lastNs = now;
        dt = Math.min(dt, 0.1);

        if (!Config.aimAssist || mc.player == null || mc.world == null || mc.currentScreen != null || Freecam.active) return;
        ClientPlayerEntity me = mc.player;

        if (Config.aimOnlyWeapon) {
            ItemStack st = me.getMainHandStack();
            if (!(st.isIn(ItemTags.SWORDS) || st.isIn(ItemTags.AXES))) return;
        }

        float td = mc.getRenderTickCounter().getTickDelta(false);
        Vec3d eye = me.getEyePos();

        Vec3d bestPoint = null;
        double bestScore = Double.MAX_VALUE;
        for (Entity e : mc.world.getEntities()) {
            if (!(e instanceof LivingEntity le) || e == me || !le.isAlive() || e instanceof ArmorStandEntity) continue;
            boolean isPlayer = e instanceof PlayerEntity;
            if (isPlayer ? !Config.aimPlayers : !Config.aimMobs) continue;
            if (!me.canSee(e)) continue;

            Vec3d p = le.getLerpedPos(td);
            double yOff = switch (Config.aimPosition) {
                case 0 -> 0.1;                       // stopy
                case 2 -> le.getHeight() * 0.9;      // glowa
                default -> le.getHeight() / 2.0;     // srodek
            };
            p = p.add(0, yOff, 0);
            if (Config.aimPrediction) {
                // przewidywanie: ruch celu z ostatniego ticka, ~2 ticki do przodu
                p = p.add((le.getX() - le.prevX) * 2.0, (le.getY() - le.prevY) * 2.0, (le.getZ() - le.prevZ) * 2.0);
            }

            double dist = eye.distanceTo(p);
            if (dist > Config.aimDistance) continue;

            double score = switch (Config.aimPriority) {
                case 1 -> le.getHealth();                                       // najmniej zycia
                case 2 -> angleTo(me, eye, p);                                  // najblizej celownika
                default -> dist;                                                // najblizej
            };
            if (score < bestScore) {
                bestScore = score;
                bestPoint = p;
            }
        }
        if (bestPoint == null) return;

        double dx = bestPoint.x - eye.x, dy = bestPoint.y - eye.y, dz = bestPoint.z - eye.z;
        float targetYaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
        float targetPitch = (float) -Math.toDegrees(Math.atan2(dy, Math.hypot(dx, dz)));

        // predkosc losowana miedzy Speed 1 i Speed 2 (% pozostalego kata na tick)
        double lo = Math.min(Config.aimSpeed1, Config.aimSpeed2), hi = Math.max(Config.aimSpeed1, Config.aimSpeed2);
        double speed = lo + RND.nextDouble() * (hi - lo);
        double perTick = Math.min(0.95, speed / 100.0 * (Config.aimMode == 1 ? 0.12 : 0.35));
        // przeliczenie na dlugosc klatki, zeby nie zalezalo od FPS
        double factor = 1.0 - Math.pow(1.0 - perTick, dt * 20.0);

        float dyaw = MathHelper.wrapDegrees(targetYaw - me.getYaw());
        me.setYaw(me.getYaw() + (float) (dyaw * factor));
        if (Config.aimVertical) {
            float dpitch = targetPitch - me.getPitch();
            me.setPitch(MathHelper.clamp(me.getPitch() + (float) (dpitch * factor), -90f, 90f));
        }
    }

    private static double angleTo(ClientPlayerEntity me, Vec3d eye, Vec3d p) {
        double dx = p.x - eye.x, dy = p.y - eye.y, dz = p.z - eye.z;
        float yaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
        float pitch = (float) -Math.toDegrees(Math.atan2(dy, Math.hypot(dx, dz)));
        float dyaw = MathHelper.wrapDegrees(yaw - me.getYaw());
        float dpitch = pitch - me.getPitch();
        return Math.hypot(dyaw, dpitch);
    }
}
