package pl.utility;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.util.math.MathHelper;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class HudRenderer {
    public static final int MARGIN = 2; // maly odstep od krawedzi ekranu (px)
    public static int lastW = 60, lastH = 10;
    public static double lastLeft = 4;   // lewa krawedz listy po przeliczeniu

    public static void render(DrawContext ctx, RenderTickCounter tc) {
        MinecraftClient mc = MinecraftClient.getInstance();
        boolean inColors = mc.currentScreen instanceof ModuleColorScreen;
        boolean inSettings = inColors || mc.currentScreen instanceof HudSettingsScreen;
        if (mc.player == null || (mc.options.hudHidden && !inSettings)) return;
        if (!Config.hud && !inSettings) return;

        List<String> names = new ArrayList<>();
        for (String m : Config.MODULES) {
            // w oknie kolorow pokazujemy wszystkie moduly jako podglad
            if (inColors || Config.isOn(m)) names.add(m);
        }
        if (names.isEmpty() && inSettings) {
            names.add("FastPlace");
            names.add("NoPush");
            names.add("Tracers");
        }
        if (names.isEmpty()) return;

        TextRenderer tr = mc.textRenderer;
        names.sort(Comparator.comparingInt((String s) -> tr.getWidth(s)).reversed());

        int maxW = 0;
        for (String n : names) maxW = Math.max(maxW, tr.getWidth(n));
        lastW = Math.max(10, (int) (maxW * Config.hudScale));
        lastH = Math.max(10, (int) (names.size() * 10 * Config.hudScale));

        // hudX = lewa krawedz (wyrownanie do lewej) albo PRAWA krawedz (wyrownanie do prawej)
        int sw = mc.getWindow().getScaledWidth();
        int sh = mc.getWindow().getScaledHeight();
        double left = Config.hudRight ? Config.hudX - lastW : Config.hudX;
        left = Math.max(MARGIN, Math.min(sw - lastW - MARGIN, left));
        double top = Math.max(MARGIN, Math.min(sh - lastH - MARGIN, Config.hudY));
        lastLeft = left;

        ctx.getMatrices().push();
        ctx.getMatrices().translate((float) left, (float) top, 0f);
        ctx.getMatrices().scale(Config.hudScale, Config.hudScale, 1f);
        for (int i = 0; i < names.size(); i++) {
            String n = names.get(i);
            int color;
            if (Config.hudRainbow) {
                float hue = ((System.currentTimeMillis() / 20 + i * 12) % 360) / 360f;
                color = 0xFF000000 | MathHelper.hsvToRgb(hue, 0.7f, 1f);
            } else if (Config.hudColorMode == 1) {
                color = 0xFF000000 | Config.moduleColor(n);
            } else if (Config.hudColorMode == 2) {
                color = 0xFF000000 | Config.banColor(n);
            } else {
                color = 0xFF000000 | Config.hudColor;
            }
            int x = Config.hudRight ? maxW - tr.getWidth(n) : 0;
            ctx.drawText(tr, n, x, i * 10, color, Config.hudShadow);
        }
        ctx.getMatrices().pop();
    }
}
