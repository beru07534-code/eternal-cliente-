package abeja.client.modules;

import abeja.client.module.Category;
import abeja.client.module.Module;
import net.minecraft.client.network.ClientPlayerEntity;

// Salta solo cada vez que tocas el suelo mientras avanzas.
public class AutoJump extends Module {
    public AutoJump() { super("AutoJump", Category.MOVEMENT); }

    @Override
    public void onTick() {
        ClientPlayerEntity p = mc.player;
        if (p == null || !p.isOnGround() || p.isSneaking()) return;
        if (mc.options.forwardKey.isPressed()) p.jump();
    }
}
