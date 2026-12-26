package fun.cataclysm.rain;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public final class RainMod implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Config.load();
        KeyMapping menu = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.rainmod.menu",
                InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_O, KeyMapping.Category.MISC));
        KeyMapping toggle = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.rainmod.toggle",
                InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN, KeyMapping.Category.MISC));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menu.consumeClick()) client.gui.setScreen(new ConfigScreen());
            while (toggle.consumeClick()) {
                Rain.INSTANCE.enabled.setValue(!Rain.INSTANCE.enabled.isValue());
                Config.save();
            }
            Rain.INSTANCE.onTick();
        });
    }
}
