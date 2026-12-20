package pl.utility;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.InputUtil;

import java.util.HashMap;
import java.util.Map;

/** Klawisze przypisane do modulow (ustawiane srodkowym klikiem w menu). */
public class Keybinds {
    public static final Map<String, Integer> binds = new HashMap<>();
    private static final Map<String, Boolean> wasDown = new HashMap<>();

    public static void tick(MinecraftClient mc) {
        if (mc.player == null || mc.getWindow() == null) return;
        long h = mc.getWindow().getHandle();
        for (Map.Entry<String, Integer> e : binds.entrySet()) {
            boolean down = InputUtil.isKeyPressed(h, e.getValue());
            boolean prev = wasDown.getOrDefault(e.getKey(), false);
            // wlaczamy tylko gdy nie ma otwartego ekranu (czat, menu itd.)
            if (down && !prev && mc.currentScreen == null) {
                Config.set(e.getKey(), !Config.isOn(e.getKey()));
            }
            wasDown.put(e.getKey(), down);
        }
    }

    public static String keyName(int code) {
        String n = InputUtil.Type.KEYSYM.createFromCode(code).getLocalizedText().getString();
        return n.length() > 8 ? n.substring(0, 8) : n;
    }
}
