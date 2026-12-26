package fun.cataclysm.rain;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import fun.cataclysm.rain.Settings.*;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

public final class Config {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("rainmod.json");

    public static void load() {
        if (!Files.exists(FILE)) return;
        try {
            JsonObject json = JsonParser.parseString(Files.readString(FILE)).getAsJsonObject();
            for (Setting s : Rain.INSTANCE.settings) {
                if (!json.has(s.name)) continue;
                var v = json.get(s.name);
                if (s instanceof BooleanSetting b) b.setValue(v.getAsBoolean());
                else if (s instanceof SliderSettings f) f.setValue(Math.max(f.min, Math.min(f.max, v.getAsFloat())));
                else if (s instanceof SelectSetting m) m.selected(v.getAsString());
                else if (s instanceof ColorSetting c) c.value(v.getAsInt());
            }
        } catch (Exception e) {
            System.err.println("[Rain] config load failed: " + e.getMessage());
        }
    }

    public static void save() {
        JsonObject json = new JsonObject();
        for (Setting s : Rain.INSTANCE.settings) {
            if (s instanceof BooleanSetting b) json.addProperty(s.name, b.isValue());
            else if (s instanceof SliderSettings f) json.addProperty(s.name, f.getValue());
            else if (s instanceof SelectSetting m) json.addProperty(s.name, m.getSelected());
            else if (s instanceof ColorSetting c) json.addProperty(s.name, c.getColor());
        }
        try {
            Files.writeString(FILE, new GsonBuilder().setPrettyPrinting().create().toJson(json));
        } catch (Exception e) {
            System.err.println("[Rain] config save failed: " + e.getMessage());
        }
    }
}
