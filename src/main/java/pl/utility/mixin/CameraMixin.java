package pl.utility.mixin;

import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.utility.Freecam;

@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow
    protected abstract void setPos(Vec3d pos);

    @Inject(method = "update", at = @At("TAIL"))
    private void utility$freecam(BlockView area, Entity focused, boolean third, boolean inverse, float td, CallbackInfo ci) {
        if (Freecam.active) setPos(Freecam.lerped(td));
    }

    // w freecamie widac wlasnego gracza (kamera "trzecioosobowa")
    @Inject(method = "isThirdPerson", at = @At("HEAD"), cancellable = true, require = 0)
    private void utility$showSelf(CallbackInfoReturnable<Boolean> cir) {
        if (Freecam.active) cir.setReturnValue(true);
    }
}
