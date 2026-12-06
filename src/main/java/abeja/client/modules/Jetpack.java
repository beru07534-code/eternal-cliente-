package abeja.client.modules;

import abeja.client.module.Category;
import abeja.client.module.Module;
import abeja.client.module.Setting;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.Vec3d;

// Mantén el salto en el aire para seguir subiendo.
public class Jetpack extends Module {
    private final Setting.Num speed = num("Speed", 0.42, 0.1, 1.0, 0.02);

    public Jetpack() { super("Jetpack", Category.MOVEMENT); }

    @Override
    public void onTick() {
        ClientPlayerEntity p = mc.player;
        if (p == null || p.isOnGround() || p.isGliding() || p.isTouchingWater()) return;
        if (mc.options.jumpKey.isPressed()) {
            Vec3d v = p.getVelocity();
            p.setVelocity(v.x, speed.value, v.z);
        }
    }
}
