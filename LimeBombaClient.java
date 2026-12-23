package pl.limebomba;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class LimeBombaClient implements ClientModInitializer {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("limebomba.key");
    public static boolean licensed;

    @Override
    public void onInitializeClient() {
        try {
            if (Files.exists(FILE)) licensed = License.isValid(Files.readString(FILE));
        } catch (IOException ignored) {
        }

        KeyBinding open = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "Otworz LimeBomba", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_J, "LimeBomba"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (open.wasPressed()) {
                client.setScreen(licensed ? new MenuScreen() : new LicenseScreen());
            }
        });
    }

    public static void save(String key) {
        licensed = true;
        try {
            Files.writeString(FILE, key.trim());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
