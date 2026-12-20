package pl.utility;

import java.util.LinkedHashMap;
import java.util.Map;

public class Config {
    public static boolean nametags = false;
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
    public static int hudColorMode = 2;         // 0 = jeden kolor, 1 = kolory modulow, 2 = ryzyko bana (domyslnie)
    public static boolean hudRight = false;     // wyrownanie do prawej
    // ustawienia modulow (prawy klik w menu)
    public static int tracersTarget = 1;     // 0 = stopy, 1 = srodek, 2 = glowa
    public static int tracersColor = 0xFFFFFF;
    public static float tracersThickness = 1f; // 0.5, 0.75, 1, 2, 3, 4, 5
    public static int espPlayerColor = 0xFF5555;
    public static int espPlayerAlpha = 35;   // % krycia wypelnienia
    public static boolean espPlayer3d = true;  // styl: 2D prostokat / 3D box
    public static boolean espItem3d = true;
    public static int espItemColor = 0xFFFF55;
    public static int espItemAlpha = 35;
    public static int fastPlaceCooldown = 0; // opoznienie miedzy uzyciami w tickach (0-4, vanilla = 4)
    // AimAssist
    public static boolean aimAssist = false;
    public static boolean aimPlayers = true, aimMobs = false;
    public static int aimMode = 0;            // 0 = Simple, 1 = Smooth
    public static float aimSpeed1 = 100f, aimSpeed2 = 97f;
    public static boolean aimPrediction = false;
    public static double aimDistance = 4.348;
    public static int aimPosition = 1;        // 0 = stopy, 1 = srodek, 2 = glowa
    public static boolean aimOnlyWeapon = false;
    public static int aimPriority = 0;        // 0 = dystans, 1 = zycie, 2 = kat
    public static boolean aimVertical = true;
    public static boolean sprint = false;
    public static boolean fastPlace = false;
    public static boolean noJumpDelay = false;

    public static final int[] PALETTE = {0xFFFFFF, 0xFF5555, 0xFFAA00, 0xFFFF55, 0x55FF55, 0x55FFFF, 0x55AAFF, 0xAA55FF, 0xFF55FF};
    public static final String[] PALETTE_NAMES = {"White", "Red", "Orange", "Yellow", "Green", "Cyan", "Blue", "Purple", "Pink"};

    public static final String[] MODULES = {
            "Fullbright", "Tracers", "NoPush", "Chams", "ESP Player", "ESP Item",
            "LogoutSpots", "PearlTrajectory", "Nametags", "Freecam", "AimAssist", "Sprint", "FastPlace", "NoJumpDelay"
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

    /** Ryzyko bana: 0 = niewykrywalny (zielony), 1 = ryzykowny (zolty), 2 = wykrywalny (czerwony). */
    public static int banRisk(String name) {
        return switch (name) {
            case "NoPush", "FastPlace", "NoJumpDelay" -> 1;
            case "Freecam", "AimAssist" -> 2;
            default -> 0;
        };
    }

    public static int banColor(String name) {
        return switch (banRisk(name)) {
            case 2 -> 0xFF5555;
            case 1 -> 0xFFFF55;
            default -> 0x55FF55;
        };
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
            case "Nametags" -> nametags;
            case "AimAssist" -> aimAssist;
            case "HUD" -> hud;
            default -> false;
        };
    }

    public static void set(String name, boolean v) {
        switch (name) {
            case "Fullbright" -> fullbright = v;
            case "Tracers" -> tracers = v;
            case "NoPush" -> noPush = v;
            case "Chams" -> chams = v;
            case "ESP Player" -> espPlayer = v;
            case "ESP Item" -> espItem = v;
            case "LogoutSpots" -> logoutSpots = v;
            case "PearlTrajectory" -> pearlTraj = v;
            case "Freecam" -> freecam = v;
            case "Sprint" -> sprint = v;
            case "FastPlace" -> fastPlace = v;
            case "NoJumpDelay" -> noJumpDelay = v;
            case "Nametags" -> nametags = v;
            case "AimAssist" -> aimAssist = v;
            case "HUD" -> hud = v;
            default -> { }
        }
    }
}
