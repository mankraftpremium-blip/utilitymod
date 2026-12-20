package pl.utility.mixin;

import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.utility.Config;

@Mixin(LivingEntity.class)
public class LivingEntityMixin {
    @Shadow private int jumpingCooldown;

    @Inject(method = "tickMovement", at = @At("HEAD"))
    private void utility$noJumpDelay(CallbackInfo ci) {
        if (Config.noJumpDelay && (Object) this instanceof ClientPlayerEntity) jumpingCooldown = 0;
    }
}
