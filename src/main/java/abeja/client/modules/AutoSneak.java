package abeja.client.modules;

import abeja.client.module.Category;
import abeja.client.module.Module;

// Te mantiene agachado sin mantener la tecla.
public class AutoSneak extends Module {
    public AutoSneak() { super("AutoSneak", Category.MOVEMENT); }

    @Override
    public void onTick() { mc.options.sneakKey.setPressed(true); }

    @Override
    public void onDisable() { mc.options.sneakKey.setPressed(false); }
}
