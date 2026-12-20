package pl.utility.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.utility.Config;

/**
 * Chams: zwykly model gracza widoczny przez sciany.
 * Rysujemy gracza od razu (flush bufora) z mocnym polygon offsetem, zeby przebil sie przez glebie.
 */
@Mixin(LivingEntityRenderer.class)
public abstract class PlayerChamsMixin {
    private static final String RENDER = "render(Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;"
            + "Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V";

    @Inject(method = RENDER, at = @At("HEAD"), require = 0)
    private void utility$chamsBegin(LivingEntityRenderState state, MatrixStack matrices,
                                    VertexConsumerProvider vcp, int light, CallbackInfo ci) {
        if (Config.chams && state instanceof PlayerEntityRenderState) {
            RenderSystem.enablePolygonOffset();
            RenderSystem.polygonOffset(1.0f, -1100000.0f);
        }
    }

    @Inject(method = RENDER, at = @At("RETURN"), require = 0)
    private void utility$chamsEnd(LivingEntityRenderState state, MatrixStack matrices,
                                  VertexConsumerProvider vcp, int light, CallbackInfo ci) {
        if (Config.chams && state instanceof PlayerEntityRenderState) {
            if (vcp instanceof VertexConsumerProvider.Immediate imm) imm.draw();
            RenderSystem.polygonOffset(0.0f, 0.0f);
            RenderSystem.disablePolygonOffset();
        }
    }
}
