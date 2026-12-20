package pl.utility;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class MenuScreen extends Screen {
    private static final String[] IDS = {
            "Fullbright", "Tracers", "NoPush", "Chams", "ESP Player", "ESP Item", "LogoutSpots",
            "PearlTrajectory", "Nametags", "HUD", "Sprint", "FastPlace", "NoJumpDelay", "Freecam"
    };
    // moduly z ustawieniami pod prawym klikiem
    private static final Set<String> HAS_SETTINGS = Set.of("HUD", "Freecam", "FastPlace", "Tracers",
            "ESP Player", "ESP Item");

    private record Entry(String id, ButtonWidget btn) {}

    private final List<Entry> entries = new ArrayList<>();
    private String bindId = null;   // modul, dla ktorego otwarte jest okienko bindu
    private int popX, popY;
    private static final int POP_W = 190, POP_H = 44;

    public MenuScreen() {
        super(Text.literal("Utility"));
    }

    @Override
    protected void init() {
        entries.clear();
        bindId = null;
        for (int i = 0; i < IDS.length; i++) {
            final String id = IDS[i];
            int x = width / 2 - 155 + (i % 2) * 160;
            int y = height / 2 - 80 + (i / 2) * 25;
            ButtonWidget btn = ButtonWidget.builder(label(id), b -> {
                Config.set(id, !Config.isOn(id));
                b.setMessage(label(id));
            }).dimensions(x, y, 150, 20).build();
            String risk = switch (Config.banRisk(id)) {
                case 2 -> "wykrywalne";
                case 1 -> "ryzykowne";
                default -> "niewykrywalne";
            };
            String tip = (HAS_SETTINGS.contains(id) ? "Prawy klik = ustawienia\n" : "") + "Srodkowy klik = bind\nBan: " + risk;
            btn.setTooltip(Tooltip.of(Text.literal(tip)));
            addDrawableChild(btn);
            entries.add(new Entry(id, btn));
        }
    }

    private Text label(String id) {
        String disp = id.equals("PearlTrajectory") ? "Pearl Trajectory" : id;
        String dot = switch (Config.banRisk(id)) {
            case 2 -> "\u00a7c";
            case 1 -> "\u00a7e";
            default -> "\u00a7a";
        };
        MutableText t = Text.literal(dot + "\u25A0 \u00a7r" + disp + ": " + (Config.isOn(id) ? "\u00a7aON" : "\u00a7cOFF"));
        Integer k = Keybinds.binds.get(id);
        if (k != null) t.append(Text.literal(" \u00a77[" + Keybinds.keyName(k) + "]"));
        return t;
    }

    private void refreshLabels() {
        for (Entry e : entries) e.btn().setMessage(label(e.id()));
    }

    private int popLeft() { return Math.max(2, Math.min(width - POP_W - 2, popX)); }
    private int popTop() { return Math.max(2, Math.min(height - POP_H - 2, popY)); }

    private boolean inPopup(double mx, double my) {
        int l = popLeft(), t = popTop();
        return mx >= l && mx <= l + POP_W && my >= t && my <= t + POP_H;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (bindId != null) {
            if (!inPopup(mx, my)) bindId = null;
            return true;
        }
        for (Entry e : entries) {
            if (!e.btn().isMouseOver(mx, my)) continue;
            if (button == 2) { // srodkowy klik = okienko bindu w miejscu klikniecia
                bindId = e.id();
                popX = (int) mx;
                popY = (int) my;
                return true;
            }
            if (button == 1 && HAS_SETTINGS.contains(e.id())) {
                client.setScreen(e.id().equals("HUD") ? new HudSettingsScreen(this)
                        : new ModuleSettingsScreen(this, e.id()));
                return true;
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, "Utility", width / 2, height / 2 - 100, 0xFFFFFF);

        if (bindId != null) {
            int l = popLeft(), t = popTop();
            ctx.getMatrices().push();
            ctx.getMatrices().translate(0, 0, 400);
            ctx.fill(l, t, l + POP_W, t + POP_H, 0xF0101018);
            ctx.drawBorder(l, t, POP_W, POP_H, 0xFFAAAAAA);
            Integer k = Keybinds.binds.get(bindId);
            String disp = bindId.equals("PearlTrajectory") ? "Pearl Trajectory" : bindId;
            ctx.drawTextWithShadow(textRenderer, "Bind " + disp + ": " + (k == null ? "brak" : Keybinds.keyName(k)),
                    l + 6, t + 6, 0xFFFFFF);
            ctx.drawTextWithShadow(textRenderer, "Nacisnij klawisz", l + 6, t + 18, 0xFFFFAA);
            ctx.drawTextWithShadow(textRenderer, "Del = usun, Esc = anuluj", l + 6, t + 29, 0xAAAAAA);
            ctx.getMatrices().pop();
        }
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (bindId != null) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
                bindId = null;
            } else if (keyCode == GLFW.GLFW_KEY_DELETE || keyCode == GLFW.GLFW_KEY_BACKSPACE) {
                Keybinds.binds.remove(bindId);
                bindId = null;
                refreshLabels();
            } else if (keyCode != GLFW.GLFW_KEY_RIGHT_SHIFT) { // RShift zostaje kluczem menu
                Keybinds.binds.put(bindId, keyCode);
                bindId = null;
                refreshLabels();
            }
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_RIGHT_SHIFT) {
            close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
