package abeja.client.modules;

import abeja.client.module.Category;
import abeja.client.module.Module;
import abeja.client.module.Setting;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

// Coloca un bloque bajo tus pies mientras caminas. Usa bloques de la barra rapida.
// Para subir en columna (torre), mantén el salto.
public class Scaffold extends Module {
    private final Setting.Num delay = num("Delay (ticks)", 0, 0, 5, 1);
    private final Setting.Bool keepSlot = bool("Restore Slot", true);
    private int wait;
    private int prevSlot = -1;

    public Scaffold() { super("Scaffold", Category.WORLD); }

    @Override
    public void onEnable() { wait = 0; prevSlot = -1; }

    @Override
    public void onDisable() { restore(); }

    private void restore() {
        ClientPlayerEntity p = mc.player;
        if (p != null && keepSlot.value && prevSlot >= 0) p.getInventory().setSelectedSlot(prevSlot);
        prevSlot = -1;
    }

    @Override
    public void onTick() {
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.world == null || mc.interactionManager == null || mc.currentScreen != null) return;
        if (wait > 0) { wait--; return; }

        BlockPos feet = p.getBlockPos().down();
        if (!mc.world.getBlockState(feet).isReplaceable()) { restore(); return; }

        int slot = findBlock(p);
        if (slot < 0) return;

        // Busca un bloque solido pegado al hueco para apoyarse en el.
        for (Direction d : Direction.values()) {
            BlockPos n = feet.offset(d);
            if (mc.world.getBlockState(n).isReplaceable()) continue;
            Direction side = d.getOpposite();
            Vec3d hitPos = Vec3d.ofCenter(n).add(Vec3d.of(side.getVector()).multiply(0.5));
            BlockHitResult hit = new BlockHitResult(hitPos, side, n, false);

            if (prevSlot < 0) prevSlot = p.getInventory().getSelectedSlot();
            p.getInventory().setSelectedSlot(slot);
            mc.interactionManager.interactBlock(p, Hand.MAIN_HAND, hit);
            p.swingHand(Hand.MAIN_HAND);
            wait = (int) delay.value;
            return;
        }
    }

    private int findBlock(ClientPlayerEntity p) {
        int cur = p.getInventory().getSelectedSlot();
        if (isPlaceable(p.getInventory().getStack(cur))) return cur;
        for (int i = 0; i < 9; i++) {
            if (isPlaceable(p.getInventory().getStack(i))) return i;
        }
        return -1;
    }

    private boolean isPlaceable(ItemStack s) {
        // Solo bloques normales: sin cofres, hornos ni otros bloques con inventario.
        return !s.isEmpty() && s.getItem() instanceof BlockItem bi && !(bi.getBlock() instanceof BlockEntityProvider);
    }
}
