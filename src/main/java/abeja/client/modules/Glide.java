package abeja.client.modules;

import abeja.client.module.Category;
import abeja.client.module.Module;
import abeja.client.module.Setting;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.Vec3d;

// Frena la caida para bajar despacio.
public class Glide extends Module {
    private final Setting.Num fall = num("Fall Speed", 0.10, 0.02, 0.30, 0.01);

    public Glide() { super("Glide", Category.MOVEMENT); }

    @Override
    public void onTick() {
        ClientPlayerEntity p = mc.player;
        if (p == null || p.isOnGround() || p.isGliding() || p.isTouchingWater()) return;
        Vec3d v = p.getVelocity();
        if (v.y < -fall.value) p.setVelocity(v.x, -fall.value, v.z);
    }
}
