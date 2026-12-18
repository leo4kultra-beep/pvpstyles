package de.pvpstyles;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class PvpStylesClient implements ClientModInitializer {
    // Falls du eine aeltere MC-Version nutzt: Hier statt Category einfach den String "key.category.pvpstyles.main" uebergeben.
    public static final KeyBinding.Category CATEGORY = KeyBinding.Category.create(Identifier.of("pvpstyles", "main"));
    public static KeyBinding OPEN;

    @Override
    public void onInitializeClient() {
        Config.load();
        OPEN = KeyBindingHelper.registerKeyBinding(
                new KeyBinding("key.pvpstyles.open", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_P, CATEGORY));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (OPEN.wasPressed()) {
                if (mc.currentScreen == null) mc.setScreen(new StylesScreen());
            }
        });
    }
}
