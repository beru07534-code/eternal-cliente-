package abeja.client;

import abeja.client.gui.ClickGuiScreen;
import abeja.client.module.Module;
import abeja.client.module.ModuleManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class AbejaClient implements ClientModInitializer {
    public static KeyBinding openKey;

    @Override
    public void onInitializeClient() {
        // Desde 1.21.9 las categorias de teclas son objetos (texto: key.category.abeja.main).
        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of("abeja", "main"));
        openKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.abeja.gui", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));
        ModuleManager.init();

        // Al inicio del tick: asi lo que fijamos (velocidad, sprint) lo procesa la fisica del juego.
        ClientTickEvents.START_CLIENT_TICK.register(client -> {
            if (client.player == null) return;
            for (Module m : ModuleManager.all()) {
                if (m.enabled) m.onTick();
            }
        });
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openKey.wasPressed()) {
                client.setScreen(new ClickGuiScreen());
            }
        });
    }
}
