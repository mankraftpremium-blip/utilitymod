package pl.utility;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.item.Items;
import net.minecraft.util.hit.HitResult;
import net.minecraft.world.RaycastContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.Box;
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
        if (!Config.tracers && !Config.nametags && !Config.espPlayer && !Config.espItem && !Config.logoutSpots && !Config.pearlTraj) {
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
                double yOff = switch (Config.tracersTarget) {
                    case 0 -> 0.0;                    // stopy
                    case 2 -> p.getHeight() * 0.9;    // glowa (poziom oczu)
                    default -> p.getHeight() / 2.0;   // srodek
                };
                Vec3d pos = p.getLerpedPos(tickDelta).add(0, yOff, 0);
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
                float th = Config.tracersThickness;
                // grubosc < 1 px oddajemy przezroczystoscia 1-pikselowej linii
                int alpha = th < 1f ? Math.max(40, (int) (th * 255)) : 255;
                drawLine(ctx, cx, cy, tx, ty, (alpha << 24) | (Config.tracersColor & 0xFFFFFF), Math.max(1, Math.round(th)));
            }
        }

        if (Config.espPlayer) {
            for (PlayerEntity p : players) {
                Vec3d off = p.getLerpedPos(tickDelta).subtract(p.getPos());
                if (Config.espPlayer3d) boxEsp3d(ctx, p.getBoundingBox().offset(off), sw, sh, Config.espPlayerColor, Config.espPlayerAlpha);
                else boxEsp(ctx, p.getBoundingBox().offset(off), sw, sh, Config.espPlayerColor, Config.espPlayerAlpha, 0);
            }
        }

        if (Config.espItem) {
            for (Entity e : mc.world.getEntities()) {
                if (e instanceof ItemEntity ie && ie.squaredDistanceTo(mc.player) < 128 * 128) {
                    Vec3d off = ie.getLerpedPos(tickDelta).subtract(ie.getPos());
                    if (Config.espItem3d) boxEsp3d(ctx, ie.getBoundingBox().offset(off), sw, sh, Config.espItemColor, Config.espItemAlpha);
                    else boxEsp(ctx, ie.getBoundingBox().offset(off), sw, sh, Config.espItemColor, Config.espItemAlpha, 6);
                }
            }
        }

        if (Config.logoutSpots) {
            for (LogoutSpots.Spot sp : LogoutSpots.spots.values()) {
                Box b = sp.box();
                double minX = 1e9, minY = 1e9, maxX = -1e9, maxY = -1e9;
                boolean ok = true;
                for (int i = 0; i < 8 && ok; i++) {
                    Vec3d c = new Vec3d((i & 1) == 0 ? b.minX : b.maxX, (i & 2) == 0 ? b.minY : b.maxY, (i & 4) == 0 ? b.minZ : b.maxZ);
                    double[] s = project(c, sw, sh);
                    if (s[4] != 1) { ok = false; break; }
                    minX = Math.min(minX, s[0]); maxX = Math.max(maxX, s[0]);
                    minY = Math.min(minY, s[1]); maxY = Math.max(maxY, s[1]);
                }
                if (!ok) continue;
                ctx.drawBorder((int) minX, (int) minY, (int) (maxX - minX), (int) (maxY - minY), 0xFFFFAA00);
                ctx.drawTextWithShadow(mc.textRenderer, sp.name() + " (logout)", (int) minX, (int) minY - 10, 0xFFFFAA00);
            }
        }

        if (Config.pearlTraj) {
            for (Entity e : mc.world.getEntities()) {
                if (e instanceof EnderPearlEntity pearl) {
                    Entity owner = pearl.getOwner();
                    String nick = owner != null ? owner.getName().getString() : null;
                    int col = owner == mc.player ? 0xFF55FFFF : 0xFFFF55FF;
                    drawPath(ctx, mc, simulate(mc, e.getPos(), e.getVelocity()), sw, sh, col, nick);
                }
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
        drawLine(ctx, x1, y1, x2, y2, 0xFFFFFFFF);
    }

    private static java.util.List<Vec3d> simulate(MinecraftClient mc, Vec3d p, Vec3d v) {
        java.util.List<Vec3d> pts = new ArrayList<>();
        pts.add(p);
        for (int i = 0; i < 150; i++) {
            Vec3d n = p.add(v);
            HitResult h = mc.world.raycast(new RaycastContext(p, n, RaycastContext.ShapeType.COLLIDER,
                    RaycastContext.FluidHandling.NONE, mc.player));
            if (h.getType() != HitResult.Type.MISS) {
                pts.add(h.getPos());
                break;
            }
            pts.add(n);
            p = n;
            v = v.multiply(0.99).add(0, -0.03, 0);
            if (p.y < mc.world.getBottomY() - 10) break;
        }
        return pts;
    }

    /** Gladka linia trajektorii + marker miejsca ladowania z nickiem gracza i czasem lotu. */
    private static void drawPath(DrawContext ctx, MinecraftClient mc, java.util.List<Vec3d> pts,
                                 int sw, int sh, int color, String nick) {
        // rzutujemy punkty i pomijamy te zbyt blisko siebie (krotkie odcinki robily przerwy w linii)
        java.util.List<double[]> line = new ArrayList<>();
        double[] prev = null;
        for (Vec3d pt : pts) {
            double[] s = project(pt, sw, sh);
            if (s[4] != 1) { prev = null; continue; }
            if (prev == null) {
                line.add(s);
            } else if (Math.hypot(s[0] - prev[0], s[1] - prev[1]) >= 3) {
                line.add(s);
            } else {
                continue;
            }
            prev = s;
        }
        // ostatni punkt (miejsce ladowania) zawsze
        double[] endPt = project(pts.get(pts.size() - 1), sw, sh);
        if (endPt[4] != 1) return;
        if (line.isEmpty() || line.get(line.size() - 1) != endPt) line.add(endPt);
        prev = endPt;

        // ciemny obrys pod spodem + jasna linia na wierzchu
        int outline = 0x70000000;
        for (int pass = 0; pass < 2; pass++) {
            for (int i = 1; i < line.size(); i++) {
                double[] a = line.get(i - 1), b = line.get(i);
                if (pass == 0) drawLine(ctx, a[0], a[1], b[0], b[1], outline, 4);
                else drawLine(ctx, a[0], a[1], b[0], b[1], color, 2);
            }
        }

        int ex = (int) prev[0], ey = (int) prev[1];
        // marker miejsca ladowania
        ctx.fill(ex - 3, ey - 3, ex + 4, ey + 4, 0xFF000000);
        ctx.fill(ex - 2, ey - 2, ex + 3, ey + 3, color);

        // czas lotu do miejsca ladowania (1 tick = 0.05 s)
        double sec = Math.max(0, pts.size() - 1) / 20.0;
        String label = (nick != null ? nick + "  " : "") + String.format(java.util.Locale.ROOT, "%.1fs", sec);
        TextRenderer tr = mc.textRenderer;
        int tw = tr.getWidth(label);
        ctx.fill(ex - tw / 2 - 3, ey - 17, ex + tw / 2 + 3, ey - 6, 0x90000000);
        ctx.drawTextWithShadow(tr, label, ex - tw / 2, ey - 15, 0xFF000000 | (color & 0xFFFFFF));
    }

    private static void drawLine(DrawContext ctx, double x1, double y1, double x2, double y2, int color) {
        drawLine(ctx, x1, y1, x2, y2, color, 1);
    }

    /** Wypelniony prostokat (ESP) obejmujacy rzutowany box; minSize = minimalny rozmiar w px. */
    private static void boxEsp(DrawContext ctx, Box b, int sw, int sh, int rgb, int alphaPct, int minSize) {
        double minX = 1e9, minY = 1e9, maxX = -1e9, maxY = -1e9;
        for (int i = 0; i < 8; i++) {
            Vec3d c = new Vec3d((i & 1) == 0 ? b.minX : b.maxX, (i & 2) == 0 ? b.minY : b.maxY, (i & 4) == 0 ? b.minZ : b.maxZ);
            double[] s = project(c, sw, sh);
            if (s[4] != 1) return;
            minX = Math.min(minX, s[0]); maxX = Math.max(maxX, s[0]);
            minY = Math.min(minY, s[1]); maxY = Math.max(maxY, s[1]);
        }
        int x1 = (int) minX, y1 = (int) minY, x2 = (int) maxX, y2 = (int) maxY;
        if (x2 - x1 < minSize) { int cx = (x1 + x2) / 2; x1 = cx - minSize / 2; x2 = cx + minSize / 2; }
        if (y2 - y1 < minSize) { int cy = (y1 + y2) / 2; y1 = cy - minSize / 2; y2 = cy + minSize / 2; }
        int fill = ((alphaPct * 255 / 100) << 24) | (rgb & 0xFFFFFF);
        ctx.fill(x1, y1, x2, y2, fill);
        ctx.drawBorder(x1, y1, x2 - x1, y2 - y1, 0xFF000000 | (rgb & 0xFFFFFF));
    }

    /** Wspolrzedne w ukladzie kamery {x, y, z} (z < 0 = przed kamera). */
    private static double[] toView(Vec3d w) {
        Vec3d d = w.subtract(camPos);
        return new double[]{d.dotProduct(right), d.dotProduct(up), -d.dotProduct(fwd)};
    }

    private static double[] viewToScreen(double[] v, int sw, int sh) {
        Vector4f c = proj.transform(new Vector4f((float) v[0], (float) v[1], (float) v[2], 1f));
        if (c.w <= 0.0001f) return null;
        double nx = c.x / c.w, ny = c.y / c.w;
        return new double[]{(nx * 0.5 + 0.5) * sw, (1 - (ny * 0.5 + 0.5)) * sh};
    }

    /**
     * 3D hitbox: krawedzie + wypelniona sylwetka boxa. Krawedzie sa przycinane do plaszczyzny bliskiej kamery,
     * wiec box nie znika, gdy stoisz tuz przy graczu / przedmiocie.
     */
    private static void boxEsp3d(DrawContext ctx, Box b, int sw, int sh, int rgb, int alphaPct) {
        final double NEAR = -0.1;
        double[][] v = new double[8][];
        for (int i = 0; i < 8; i++) {
            v[i] = toView(new Vec3d((i & 1) == 0 ? b.minX : b.maxX, (i & 2) == 0 ? b.minY : b.maxY, (i & 4) == 0 ? b.minZ : b.maxZ));
        }
        List<double[]> pts = new ArrayList<>();
        List<double[][]> segs = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            if (v[i][2] <= NEAR) {
                double[] sp = viewToScreen(v[i], sw, sh);
                if (sp != null) pts.add(sp);
            }
        }
        for (int i = 0; i < 8; i++) {
            for (int bit = 1; bit <= 4; bit <<= 1) {
                if ((i & bit) != 0) continue;
                double[] a = v[i], d = v[i | bit];
                boolean fa = a[2] <= NEAR, fd = d[2] <= NEAR;
                if (!fa && !fd) continue;
                double[] pa = a, pd = d;
                if (!fa || !fd) {
                    double t = (NEAR - a[2]) / (d[2] - a[2]);
                    double[] m = {a[0] + t * (d[0] - a[0]), a[1] + t * (d[1] - a[1]), NEAR};
                    if (!fa) pa = m; else pd = m;
                    double[] sm = viewToScreen(m, sw, sh);
                    if (sm != null) pts.add(sm);
                }
                double[] sa = viewToScreen(pa, sw, sh), sd = viewToScreen(pd, sw, sh);
                if (sa != null && sd != null) segs.add(new double[][]{sa, sd});
            }
        }
        if (pts.size() < 3) return;

        int fill = ((alphaPct * 255 / 100) << 24) | (rgb & 0xFFFFFF);
        int line = 0xFF000000 | (rgb & 0xFFFFFF);

        // otoczka wypukla (monotone chain)
        pts.sort(Comparator.<double[]>comparingDouble(p -> p[0]).thenComparingDouble(p -> p[1]));
        List<double[]> hull = new ArrayList<>();
        for (int pass = 0; pass < 2; pass++) {
            int start = hull.size();
            for (double[] p : pts) {
                while (hull.size() >= start + 2 && cross(hull.get(hull.size() - 2), hull.get(hull.size() - 1), p) <= 0)
                    hull.remove(hull.size() - 1);
                hull.add(p);
            }
            hull.remove(hull.size() - 1);
            java.util.Collections.reverse(pts);
        }
        if (hull.size() < 3) return;

        // wypelnienie wierszami
        double minY = 1e18, maxY = -1e18;
        for (double[] p : hull) { minY = Math.min(minY, p[1]); maxY = Math.max(maxY, p[1]); }
        int y0 = (int) Math.max(0, Math.floor(minY)), y1 = (int) Math.min(sh - 1, Math.ceil(maxY));
        for (int y = y0; y <= y1; y++) {
            double yc = y + 0.5, lo = 1e18, hi = -1e18;
            for (int i = 0; i < hull.size(); i++) {
                double[] p = hull.get(i), q = hull.get((i + 1) % hull.size());
                if ((p[1] <= yc && q[1] > yc) || (q[1] <= yc && p[1] > yc)) {
                    double x = p[0] + (yc - p[1]) * (q[0] - p[0]) / (q[1] - p[1]);
                    lo = Math.min(lo, x);
                    hi = Math.max(hi, x);
                }
            }
            if (hi < lo) continue;
            int xa = (int) Math.max(0, lo), xb = (int) Math.min(sw, hi + 1);
            if (xb > xa) ctx.fill(xa, y, xb, y + 1, fill);
        }

        // krawedzie: ciemny obrys pod spodem + wyrazna kolorowa linia
        for (int pass = 0; pass < 2; pass++) {
            for (double[][] sg : segs) {
                if (pass == 0) drawLine(ctx, sg[0][0], sg[0][1], sg[1][0], sg[1][1], 0xB0000000, 4);
                else drawLine(ctx, sg[0][0], sg[0][1], sg[1][0], sg[1][1], line, 2);
            }
        }
    }

    private static double cross(double[] o, double[] a, double[] b) {
        return (a[0] - o[0]) * (b[1] - o[1]) - (a[1] - o[1]) * (b[0] - o[0]);
    }

    private static void drawLine(DrawContext ctx, double x1, double y1, double x2, double y2, int color, int thickness) {
        double dx = x2 - x1, dy = y2 - y1;
        float len = (float) Math.hypot(dx, dy);
        if (len < 1f) return;
        MatrixStack m = ctx.getMatrices();
        m.push();
        m.translate(x1, y1, 0);
        m.multiply(RotationAxis.POSITIVE_Z.rotation((float) Math.atan2(dy, dx)));
        m.scale(1f, thickness * 0.5f, 1f);
        ctx.fill(-1, -1, (int) Math.ceil(len) + 1, 1, color);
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
