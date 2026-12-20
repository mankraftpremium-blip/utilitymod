package pl.utility.mixin;

import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.utility.Config;

@Mixin(EntityRenderer.class)
public class EntityRendererMixin {
    // Ukrywa standardowe nametagi graczy, gdy wlaczone sa wlasne.
    @Inject(method = "hasLabel", at = @At("HEAD"), cancellable = true)
    private void utility$hideVanillaLabel(Entity entity, double sqDist, CallbackInfoReturnable<Boolean> cir) {
        if (Config.nametags && entity instanceof PlayerEntity) {
            cir.setReturnValue(false);
        }
    }
}
