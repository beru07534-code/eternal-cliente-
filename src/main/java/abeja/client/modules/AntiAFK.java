package abeja.client.modules;

import abeja.client.module.Category;
import abeja.client.module.Module;
import abeja.client.module.Setting;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.Hand;

// Hace una accion pequena cada cierto tiempo para que no te echen por inactividad.
public class AntiAFK extends Module {
    private final Setting.Num seconds = num("Every (seconds)", 15, 3, 60, 1);
    private int ticks;
    private boolean flip;

    public AntiAFK() { super("AntiAFK", Category.MISC); }

    @Override
    public void onEnable() { ticks = 0; }

    @Override
    public void onTick() {
        ClientPlayerEntity p = mc.player;
        if (p == null) return;
        if (++ticks < (int) (seconds.value * 20)) return;
        ticks = 0;
        flip = !flip;
        p.setYaw(p.getYaw() + (flip ? 2.0f : -2.0f));
        p.swingHand(Hand.MAIN_HAND);
    }
}
