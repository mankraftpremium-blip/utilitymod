package pl.limebomba;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public class LicenseScreen extends Screen {
    private TextFieldWidget field;
    private String message = "";

    public LicenseScreen() {
        super(Text.literal("LimeBomba - licencja"));
    }

    @Override
    protected void init() {
        String old = field == null ? "" : field.getText();
        field = new TextFieldWidget(textRenderer, width / 2 - 110, height / 2 - 10, 220, 20, Text.literal("Licencja"));
        field.setMaxLength(64);
        field.setText(old);
        addDrawableChild(field);
        setInitialFocus(field);

        addDrawableChild(ButtonWidget.builder(Text.literal("Aktywuj"), b -> {
            if (License.isValid(field.getText())) {
                LimeBombaClient.save(field.getText());
                client.setScreen(new MenuScreen());
            } else {
                message = "Niepoprawna licencja";
            }
        }).dimensions(width / 2 - 60, height / 2 + 20, 120, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, height / 2 - 35, 0x80FF20);
        context.drawCenteredTextWithShadow(textRenderer, message, width / 2, height / 2 + 48, 0xFF5555);
    }
}
