package fun.cataclysm.rain;

import fun.cataclysm.rain.Settings.*;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.Locale;

public final class ConfigScreen extends Screen {
    private static final int W = 154;
    private int page;

    public ConfigScreen() {
        super(Component.literal("Rain"));
    }

    @Override
    protected void init() {
        List<Setting> visible = Rain.INSTANCE.settings.stream().filter(Setting::isVisible).toList();
        int rows = Math.max(3, (height - 70) / 22);
        int perPage = rows * 2;
        int pages = (visible.size() + perPage - 1) / perPage;
        page = Math.max(0, Math.min(page, pages - 1));

        for (int i = 0; i < perPage && page * perPage + i < visible.size(); i++) {
            Setting s = visible.get(page * perPage + i);
            add(s, width / 2 - W - 4 + (i % 2) * (W + 8), 28 + (i / 2) * 22);
        }

        int y = height - 26;
        addRenderableWidget(Button.builder(Component.literal("<"), b -> { page--; rebuildWidgets(); })
                .bounds(width / 2 - 100, y, 30, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Готово"), b -> onClose())
                .bounds(width / 2 - 66, y, 132, 20).build());
        addRenderableWidget(Button.builder(Component.literal(">"), b -> { page++; rebuildWidgets(); })
                .bounds(width / 2 + 70, y, 30, 20).build());
    }

    private void add(Setting s, int x, int y) {
        Tooltip tip = Tooltip.create(Component.literal(s.description));
        if (s instanceof SliderSettings f) {
            AbstractSliderButton slider = new AbstractSliderButton(x, y, W, 20, Component.empty(),
                    (f.getValue() - f.min) / (f.max - f.min)) {
                { updateMessage(); }

                @Override
                protected void updateMessage() {
                    setMessage(Component.literal(f.name + ": " + String.format(Locale.ROOT, "%.2f", f.getValue())));
                }

                @Override
                protected void applyValue() {
                    f.setValue((float) (f.min + value * (f.max - f.min)));
                }
            };
            slider.setTooltip(tip);
            addRenderableWidget(slider);
            return;
        }
        Button button = Button.builder(Component.literal(label(s)), b -> {
            if (s instanceof BooleanSetting v) v.setValue(!v.isValue());
            else if (s instanceof SelectSetting m) {
                m.selected(m.options.get((m.options.indexOf(m.getSelected()) + 1) % m.options.size()));
            } else if (s instanceof ColorSetting c) {
                int[] palette = {0xFFBFD8E6, 0xFF7C9CFF, 0xFFFFFFFF, 0xFFFF6B6B, 0xFF6BFFB0, 0xFFC58BFF, 0xFFFFD56B};
                int next = 0;
                for (int i = 0; i < palette.length; i++) {
                    if (palette[i] == c.getColor()) next = (i + 1) % palette.length;
                }
                c.value(palette[next]);
            }
            rebuildWidgets();
        }).bounds(x, y, W, 20).tooltip(tip).build();
        addRenderableWidget(button);
    }

    private static String label(Setting s) {
        if (s instanceof BooleanSetting b) return s.name + ": " + (b.isValue() ? "ON" : "OFF");
        if (s instanceof SelectSetting m) return s.name + ": " + m.getSelected();
        return s.name + ": #" + String.format("%06X", ((ColorSetting) s).getColor() & 0xFFFFFF);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        graphics.centeredText(font, "Rain — настройки", width / 2, 10, 0xFFFFFFFF);
    }

    @Override
    public void onClose() {
        Config.save();
        minecraft.gui.setScreen(null);
    }
}
