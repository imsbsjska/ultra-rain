package fun.cataclysm.rain;

import java.util.List;
import java.util.function.BooleanSupplier;

public final class Settings {
    public abstract static class Setting {
        public final String name;
        public final String description;
        private BooleanSupplier visibility = () -> true;

        Setting(String name, String description) {
            this.name = name;
            this.description = description;
        }

        public boolean isVisible() { return visibility.getAsBoolean(); }
        void setVisibility(BooleanSupplier s) { visibility = s; }
    }

    public static final class BooleanSetting extends Setting {
        private boolean value;
        BooleanSetting(String n, String d) { super(n, d); }
        public BooleanSetting setValue(boolean v) { value = v; return this; }
        public boolean isValue() { return value; }
        BooleanSetting visible(BooleanSupplier s) { setVisibility(s); return this; }
    }

    public static final class SliderSettings extends Setting {
        private float value;
        public float min, max;
        SliderSettings(String n, String d) { super(n, d); }
        public SliderSettings setValue(float v) { value = v; return this; }
        public float getValue() { return value; }
        SliderSettings range(float a, float b) { min = a; max = b; return this; }
        SliderSettings visible(BooleanSupplier s) { setVisibility(s); return this; }
    }

    public static final class SelectSetting extends Setting {
        public List<String> options;
        private String selected;
        SelectSetting(String n, String d) { super(n, d); }
        SelectSetting value(String... v) { options = List.of(v); return this; }
        public SelectSetting selected(String v) { if (options.contains(v)) selected = v; return this; }
        public String getSelected() { return selected; }
        public boolean isSelected(String v) { return v.equals(selected); }
        SelectSetting visible(BooleanSupplier s) { setVisibility(s); return this; }
    }

    public static final class ColorSetting extends Setting {
        private int color;
        ColorSetting(String n, String d) { super(n, d); }
        public ColorSetting value(int c) { color = c; return this; }
        public int getColor() { return color; }
        ColorSetting visible(BooleanSupplier s) { setVisibility(s); return this; }
    }
}
