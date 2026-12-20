package pl.utility;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class UtilityClient implements ClientModInitializer {
    public static KeyBinding menuKey;

    @Override
    public void onInitializeClient() {
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.utility.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "category.utility"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new MenuScreen());
            }
            Keybinds.tick(client);
            fullbrightTick(client);
            Freecam.tick(client);
            LogoutSpots.tick(client);
            if (Config.sprint && client.player != null && client.player.input.movementForward > 0
                    && !client.player.isSneaking() && !client.player.horizontalCollision
                    && client.player.getHungerManager().getFoodLevel() > 6) {
                client.player.setSprinting(true);
            }
        });

        WorldRenderEvents.AFTER_TRANSLUCENT.register(Overlay::capture);
        WorldRenderEvents.START.register(ctx -> AimAssist.frame(MinecraftClient.getInstance()));
        HudRenderCallback.EVENT.register(Overlay::render);
        HudRenderCallback.EVENT.register(HudRenderer::render);
    }

    private static boolean fbAdded = false;

    private static void fullbrightTick(MinecraftClient client) {
        ClientPlayerEntity p = client.player;
        if (p == null) {
            fbAdded = false;
            return;
        }
        if (Config.fullbright) {
            if (!p.hasStatusEffect(StatusEffects.NIGHT_VISION)) {
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 100000, 0, false, false, false));
                fbAdded = true;
            }
        } else if (fbAdded) {
            p.removeStatusEffect(StatusEffects.NIGHT_VISION);
            fbAdded = false;
        }
    }
}
