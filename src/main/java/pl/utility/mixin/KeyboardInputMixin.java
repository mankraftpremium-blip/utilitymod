package pl.utility.mixin;

import net.minecraft.client.input.Input;
import net.minecraft.client.input.KeyboardInput;
import net.minecraft.util.PlayerInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.utility.Config;
import pl.utility.Freecam;

@Mixin(KeyboardInput.class)
public class KeyboardInputMixin {
    @Inject(method = "tick", at = @At("TAIL"), require = 0)
    private void utility$cancelMove(CallbackInfo ci) {
        if (Freecam.active && Config.freecamCancelMove) {
            Input in = (Input) (Object) this;
            in.playerInput = PlayerInput.DEFAULT;
            in.movementForward = 0f;
            in.movementSideways = 0f;
        }
    }
}
