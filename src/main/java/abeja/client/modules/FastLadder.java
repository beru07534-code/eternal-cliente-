package abeja.client.modules;

import abeja.client.module.Category;
import abeja.client.module.Module;
import abeja.client.module.Setting;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.Vec3d;

// Sube escaleras y enredaderas mas rapido.
public class FastLadder extends Module {
    private final Setting.Num speed = num("Speed", 0.30, 0.1, 0.8, 0.02);

    public FastLadder() { super("FastLadder", Category.MOVEMENT); }

    @Override
    public void onTick() {
        ClientPlayerEntity p = mc.player;
        if (p == null || !p.isClimbing()) return;
        if (mc.options.forwardKey.isPressed() || mc.options.jumpKey.isPressed()) {
            Vec3d v = p.getVelocity();
            p.setVelocity(v.x, speed.value, v.z);
        }
    }
}
