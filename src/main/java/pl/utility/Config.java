package pl.utility;

import java.util.LinkedHashMap;
import java.util.Map;

public class Config {
    public static boolean nametags = false; // nieuzywane
    public static boolean tracers = false;
    public static boolean noPush = false;
    public static boolean fullbright = false;
    public static boolean chams = false;
    public static boolean espPlayer = false;
    public static boolean espItem = false;
    public static boolean freecam = false;
    public static boolean freecamCancelMove = true;
    public static double freecamSpeed = 0.6;
    public static boolean logoutSpots = false;
    public static boolean pearlTraj = false;
    public static boolean hud = false;
    public static double hudX = 4, hudY = 4;
    public static int hudColor = 0xFFFFFF;
    public static boolean hudRainbow = false;
    public static boolean hudShadow = true;
    public static float hudScale = 1.0f;
    public static boolean hudPerModule = true;  // kazdy modul ma swoj kolor
    public static boolean hudRight = false;     // wyrownanie do prawej
    public static boolean sprint = false;
    public static boolean fastPlace = false;
    public static boolean noJumpDelay = false;

    public static final int[] PALETTE = {0xFFFFFF, 0xFF5555, 0xFFAA00, 0xFFFF55, 0x55FF55, 0x55FFFF, 0x55AAFF, 0xAA55FF, 0xFF55FF};
    public static final String[] PALETTE_NAMES = {"White", "Red", "Orange", "Yellow", "Green", "Cyan", "Blue", "Purple", "Pink"};

    public static final String[] MODULES = {
            "Fullbright", "Tracers", "NoPush", "Chams", "ESP Player", "ESP Item",
            "LogoutSpots", "PearlTrajectory", "Freecam", "Sprint", "FastPlace", "NoJumpDelay"
    };

    // kolor kazdego modulu na HUD (domyslnie rozne kolory z palety, bez bialego)
    public static final Map<String, Integer> moduleColors = new LinkedHashMap<>();

    static {
        for (int i = 0; i < MODULES.length; i++) {
            moduleColors.put(MODULES[i], PALETTE[1 + (i % (PALETTE.length - 1))]);
        }
    }

    public static int moduleColor(String name) {
        return moduleColors.getOrDefault(name, 0xFFFFFF);
    }

    public static boolean isOn(String name) {
        return switch (name) {
            case "Fullbright" -> fullbright;
            case "Tracers" -> tracers;
            case "NoPush" -> noPush;
            case "Chams" -> chams;
            case "ESP Player" -> espPlayer;
            case "ESP Item" -> espItem;
            case "LogoutSpots" -> logoutSpots;
            case "PearlTrajectory" -> pearlTraj;
            case "Freecam" -> freecam;
            case "Sprint" -> sprint;
            case "FastPlace" -> fastPlace;
            case "NoJumpDelay" -> noJumpDelay;
            default -> false;
        };
    }
}
