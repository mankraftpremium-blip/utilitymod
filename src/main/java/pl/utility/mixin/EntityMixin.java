package pl.utility.mixin;

import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.utility.Config;

@Mixin(Entity.class)
public class EntityMixin {
    @Inject(method = "pushAwayFrom", at = @At("HEAD"), cancellable = true)
    private void utility$noPush(Entity other, CallbackInfo ci) {
        if (Config.noPush && (Object) this instanceof ClientPlayerEntity) ci.cancel();
    }

    @Inject(method = "isGlowing", at = @At("HEAD"), cancellable = true)
    private void utility$chams(CallbackInfoReturnable<Boolean> cir) {
        boolean pl = Config.chams && (Object) this instanceof PlayerEntity
                && (Object) this != MinecraftClient.getInstance().player;
        boolean it = Config.espItem && (Object) this instanceof ItemEntity;
        if (pl || it) {
            cir.setReturnValue(true);
        }
    }
}
