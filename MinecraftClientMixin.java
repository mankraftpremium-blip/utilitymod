package pl.utility.mixin;

import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.utility.Config;

@Mixin(MinecraftClient.class)
public class MinecraftClientMixin {
    @Shadow private int itemUseCooldown;

    // doItemUse ustawia cooldown na 4, wiec skracamy go na poczatku nastepnego ticka
    @Inject(method = "tick", at = @At("HEAD"))
    private void utility$fastPlace(CallbackInfo ci) {
        if (Config.fastPlace) {
            int delay = Math.max(0, Math.min(4, Config.fastPlaceCooldown));
            if (itemUseCooldown > delay) itemUseCooldown = delay;
        }
    }
}
