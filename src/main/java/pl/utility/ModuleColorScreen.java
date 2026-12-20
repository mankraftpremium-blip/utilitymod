package pl.utility;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

public class ModuleColorScreen extends Screen {
    private final Screen parent;
    private final List<ButtonWidget> buttons = new ArrayList<>();
    private int allIdx = 0;

    private Text allLabel() {
        int c = Config.PALETTE[allIdx];
        return Text.literal("All modules: " + Config.PALETTE_NAMES[allIdx]).styled(s -> s.withColor(c));
    }

    public ModuleColorScreen(Screen parent) {
        super(Text.literal("Module colors"));
        this.parent = parent;
    }

    private static int indexOf(int color) {
        for (int i = 0; i < Config.PALETTE.length; i++) if (Config.PALETTE[i] == color) return i;
        return 0;
    }

    private static Text label(String module) {
        int c = Config.moduleColor(module);
        return Text.literal(module).styled(s -> s.withColor(c));
    }

    private void cycle(String module, int dir) {
        int n = Config.PALETTE.length;
        int i = (indexOf(Config.moduleColor(module)) + dir + n) % n;
        Config.moduleColors.put(module, Config.PALETTE[i]);
    }

    @Override
    protected void init() {
        buttons.clear();
        int w = 150, h = 20;
        int top = height / 2 - 85;
        for (int i = 0; i < Config.MODULES.length; i++) {
            final String m = Config.MODULES[i];
            int x = width / 2 - 155 + (i % 2) * 160;
            int y = top + (i / 2) * 25;
            ButtonWidget b = ButtonWidget.builder(label(m), btn -> {
                cycle(m, 1);
                btn.setMessage(label(m));
            }).dimensions(x, y, w, h).build();
            buttons.add(b);
            addDrawableChild(b);
        }
        int rows = (Config.MODULES.length + 1) / 2;
        // jeden kolor dla wszystkich modulow naraz
        int allX = width / 2 - 155 + (Config.MODULES.length % 2) * 160;
        int allY = top + (Config.MODULES.length / 2) * 25;
        addDrawableChild(ButtonWidget.builder(allLabel(), b -> {
            allIdx = (allIdx + 1) % Config.PALETTE.length;
            for (String m : Config.MODULES) Config.moduleColors.put(m, Config.PALETTE[allIdx]);
            for (int i = 0; i < buttons.size(); i++) buttons.get(i).setMessage(label(Config.MODULES[i]));
            b.setMessage(allLabel());
        }).dimensions(allX, allY, 150, 20).build());
        if (Config.MODULES.length % 2 == 0) rows++;
        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close())
                .dimensions(width / 2 - 75, top + rows * 25 + 5, 150, 20).build());
    }

    // prawy klik = poprzedni kolor
    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button == 1) {
            for (int i = 0; i < buttons.size(); i++) {
                ButtonWidget b = buttons.get(i);
                if (b.isMouseOver(mx, my)) {
                    cycle(Config.MODULES[i], -1);
                    b.setMessage(label(Config.MODULES[i]));
                    return true;
                }
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, "Kolory modulow - lewy klik: nastepny, prawy klik: poprzedni",
                width / 2, height / 2 - 100, 0xFFFFFF);
    }

    @Override
    public void close() {
        client.setScreen(parent);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
