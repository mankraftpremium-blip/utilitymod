package pl.utility;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Vector4f;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Overlay {
    private static Matrix4f proj;
    private static Vec3d camPos = Vec3d.ZERO;
    private static Vec3d fwd = new Vec3d(0, 0, 1);
    private static Vec3d right = new Vec3d(-1, 0, 0);
    private static Vec3d up = new Vec3d(0, 1, 0);
    private static float tickDelta;
    private static boolean ready;

    private static final float SCALE = 0.8f;

    /** Zapisuje dane kamery z renderu swiata (uzywane do rzutowania na ekran). */
    public static void capture(WorldRenderContext ctx) {
        if (!Config.tracers && !Config.nametags) {
            ready = false;
            return;
        }
        Matrix4f p = ctx.projectionMatrix();
        if (p == null) {
            ready = false;
            return;
        }
        proj = new Matrix4f(p);
        Camera cam = ctx.camera();
        camPos = cam.getPos();
        fwd = Vec3d.fromPolar(cam.getPitch(), cam.getYaw());
        right = fwd.crossProduct(new Vec3d(0, 1, 0)).normalize();
        up = right.crossProduct(fwd);
        tickDelta = ctx.tickCounter().getTickDelta(false);
        ready = true;
    }

    /** {screenX, screenY, viewX, viewY, inFront(1/0)} */
    private static double[] project(Vec3d w, int sw, int sh) {
        Vec3d d = w.subtract(camPos);
        double vx = d.dotProduct(right);
        double vy = d.dotProduct(up);
        double vz = -d.dotProduct(fwd);
        Vector4f c = proj.transform(new Vector4f((float) vx, (float) vy, (float) vz, 1f));
        if (vz < 0 && c.w > 0.0001f) {
            double nx = c.x / c.w, ny = c.y / c.w;
            return new double[]{(nx * 0.5 + 0.5) * sw, (1 - (ny * 0.5 + 0.5)) * sh, vx, vy, 1};
        }
        return new double[]{0, 0, vx, vy, 0};
    }

    public static void render(DrawContext ctx, RenderTickCounter tc) {
        if (!ready || proj == null) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null || mc.options.hudHidden) return;

        int sw = mc.getWindow().getScaledWidth();
        int sh = mc.getWindow().getScaledHeight();

        List<PlayerEntity> players = new ArrayList<>();
        for (PlayerEntity p : mc.world.getPlayers()) {
            if (p != mc.player) players.add(p);
        }

        if (Config.tracers) {
            double cx = sw / 2.0, cy = sh / 2.0;
            for (PlayerEntity p : players) {
                Vec3d pos = p.getLerpedPos(tickDelta).add(0, p.getHeight() / 2.0, 0);
                double[] s = project(pos, sw, sh);
                double tx, ty;
                if (s[4] == 1) {
                    tx = s[0];
                    ty = s[1];
                } else {
                    double len = Math.hypot(s[2], s[3]);
                    if (len < 1e-6) continue;
                    tx = cx + s[2] / len * 3000;
                    ty = cy - s[3] / len * 3000;
                }
                drawLine(ctx, cx, cy, tx, ty);
            }
        }

        if (Config.nametags) {
            players.sort(Comparator.comparingDouble((PlayerEntity p) -> mc.player.squaredDistanceTo(p)).reversed());
            for (PlayerEntity p : players) {
                Vec3d pos = p.getLerpedPos(tickDelta).add(0, p.getHeight() + 0.35, 0);
                double[] s = project(pos, sw, sh);
                if (s[4] != 1) continue;
                drawNametag(ctx, mc, p, s[0], s[1]);
            }
        }
    }

    private static void drawLine(DrawContext ctx, double x1, double y1, double x2, double y2) {
        double dx = x2 - x1, dy = y2 - y1;
        float len = (float) Math.hypot(dx, dy);
        if (len < 1f) return;
        MatrixStack m = ctx.getMatrices();
        m.push();
        m.translate(x1, y1, 0);
        m.multiply(RotationAxis.POSITIVE_Z.rotation((float) Math.atan2(dy, dx)));
        m.scale(1f, 0.75f, 1f);
        ctx.fill(0, -1, (int) len, 1, 0xFFFFFFFF);
        m.pop();
    }

    private static void drawNametag(DrawContext ctx, MinecraftClient mc, PlayerEntity p, double sx, double sy) {
        TextRenderer tr = mc.textRenderer;

        float health = p.getHealth() + p.getAbsorptionAmount();
        int hp = (int) Math.ceil(health);
        float ratio = p.getHealth() / Math.max(1f, p.getMaxHealth());
        int hpColor = ratio >= 0.75f ? 0x55FF55 : ratio >= 0.4f ? 0xFFFF55 : 0xFF5555;

        int ping = 0;
        if (mc.getNetworkHandler() != null) {
            PlayerListEntry e = mc.getNetworkHandler().getPlayerListEntry(p.getUuid());
            if (e != null) ping = e.getLatency();
        }

        MutableText text = p.getDisplayName().copy();
        text.append(Text.literal(" " + hp).styled(st -> st.withColor(hpColor)));
        text.append(Text.literal(" " + ping + "ms").formatted(Formatting.GRAY));

        List<ItemStack> items = new ArrayList<>();
        ItemStack[] all = {
                p.getMainHandStack(), p.getOffHandStack(),
                p.getEquippedStack(EquipmentSlot.HEAD), p.getEquippedStack(EquipmentSlot.CHEST),
                p.getEquippedStack(EquipmentSlot.LEGS), p.getEquippedStack(EquipmentSlot.FEET)
        };
        for (ItemStack st : all) if (!st.isEmpty()) items.add(st);

        int tw = tr.getWidth(text);

        MatrixStack m = ctx.getMatrices();
        m.push();
        m.translate(sx, sy, 0);
        m.scale(SCALE, SCALE, 1f);

        ctx.fill(-tw / 2 - 2, -11, tw / 2 + 2, 1, 0x80000000);
        ctx.drawTextWithShadow(tr, text, -tw / 2, -9, 0xFFFFFFFF);

        int rowW = items.size() * 17;
        int x = -rowW / 2;
        int y = -11 - 18;
        for (ItemStack st : items) {
            ctx.drawItem(st, x, y);
            ctx.drawStackOverlay(tr, st, x, y);
            x += 17;
        }
        m.pop();
    }
}
