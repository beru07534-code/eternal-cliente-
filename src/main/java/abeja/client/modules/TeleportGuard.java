package abeja.client.modules;

import abeja.client.module.Category;
import abeja.client.module.Module;
import abeja.client.module.ModuleManager;
import abeja.client.module.Setting;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;

import java.util.Set;

// Si el servidor te devuelve de golpe a otro sitio (salto de posicion muy grande en un tick),
// apaga los modulos de movimiento para que no sigan peleando con el servidor.
public class TeleportGuard extends Module {
    private static final Set<String> MOVE = Set.of("ElytraFly", "Glide", "Jetpack", "FastLadder", "AutoJump");
    private final Setting.Num distance = num("Distance (blocks)", 6, 3, 20, 1);
    private double lx, ly, lz;
    private boolean have;
    private ClientWorld lastWorld;

    public TeleportGuard() { super("TeleportGuard", Category.MISC); }

    @Override
    public void onEnable() { have = false; }

    @Override
    public void onTick() {
        ClientPlayerEntity p = mc.player;
        if (p == null) return;
        if (mc.world != lastWorld) { lastWorld = mc.world; have = false; }   // cambio de mundo o dimension
        if (have && p.age > 40) {
            double d = Math.sqrt(Math.pow(p.getX() - lx, 2) + Math.pow(p.getY() - ly, 2) + Math.pow(p.getZ() - lz, 2));
            if (d > distance.value) {
                boolean any = false;
                for (abeja.client.module.Module m : ModuleManager.all()) {
                    if (m.enabled && MOVE.contains(m.name)) { m.disable(); any = true; }
                }
                if (any) chat("Te movieron " + String.format("%.1f", d) + " bloques de golpe: apague los modulos de movimiento.");
            }
        }
        lx = p.getX(); ly = p.getY(); lz = p.getZ();
        have = true;
    }
}
