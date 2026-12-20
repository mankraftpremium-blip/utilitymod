package pl.utility;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

public class Tracers {
    public static void render(WorldRenderContext ctx) {
        if (!Config.tracers) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null) return;
        MatrixStack ms = ctx.matrixStack();
        if (ms == null) return;

        Matrix4f mat = ms.peek().getPositionMatrix();
        Camera cam = ctx.camera();
        Vec3d camPos = cam.getPos();
        float tick = ctx.tickCounter().getTickDelta(false);
        Vec3d start = Vec3d.fromPolar(cam.getPitch(), cam.getYaw()).multiply(0.5);

        BufferBuilder buf = Tessellator.getInstance().begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);
        int count = 0;
        for (PlayerEntity p : mc.world.getPlayers()) {
            if (p == mc.player) continue;
            Vec3d pos = p.getLerpedPos(tick).subtract(camPos).add(0, p.getHeight() / 2.0, 0);
            double dist = mc.player.distanceTo(p);
            float t = (float) Math.min(dist / 60.0, 1.0);
            float r = t, g = 1f - t, b = 0.2f;
            buf.vertex(mat, (float) start.x, (float) start.y, (float) start.z).color(r, g, b, 1f);
            buf.vertex(mat, (float) pos.x, (float) pos.y, (float) pos.z).color(r, g, b, 1f);
            count++;
        }
        if (count == 0) return;

        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
        RenderSystem.disableDepthTest();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.lineWidth(2f);
        BufferRenderer.drawWithGlobalProgram(buf.end());
        RenderSystem.lineWidth(1f);
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
    }
}
