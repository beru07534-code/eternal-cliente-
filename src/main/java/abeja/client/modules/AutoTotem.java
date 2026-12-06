package abeja.client.modules;

import abeja.client.module.Category;
import abeja.client.module.Module;
import abeja.client.module.Setting;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;

// Mantiene un Totem de la Inmortalidad en la mano secundaria. Busca en TODO el inventario.
// Con poca vida ignora el retraso, y avisa cuando quedan pocos o ninguno.
public class AutoTotem extends Module {
    private final Setting.Num delay = num("Delay (ticks)", 1, 0, 10, 1);
    private final Setting.Bool panic = bool("Panic Mode", true);
    private final Setting.Num panicHealth = num("Panic Health", 8, 2, 18, 0.5);
    private final Setting.Bool notify = bool("Notify Low/Out", true);
    private final Setting.Num lowCount = num("Warn When Totems <=", 1, 0, 8, 1);
    private int wait;
    private boolean warnedLow, warnedOut;

    public AutoTotem() { super("AutoTotem", Category.COMBAT); }

    @Override
    public void onEnable() { wait = 0; warnedLow = false; warnedOut = false; }

    @Override
    public void onTick() {
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.interactionManager == null || mc.currentScreen != null) return;

        boolean urgent = panic.value && p.getHealth() <= panicHealth.value;
        if (wait > 0 && !urgent) { wait--; return; }

        // Cuantos totems tienes en total (inventario + mano secundaria).
        int count = 0;
        for (int i = 0; i < 36; i++) {
            if (p.getInventory().getStack(i).isOf(Items.TOTEM_OF_UNDYING)) count += p.getInventory().getStack(i).getCount();
        }
        boolean offTotem = p.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING);
        if (offTotem) count += p.getOffHandStack().getCount();

        if (notify.value) {
            int warnAt = (int) lowCount.value;
            if (count == 0 && !warnedOut) { chat("\u00A7c\u00A1Te quedaste sin totems!"); warnedOut = true; }
            else if (count > 0) warnedOut = false;
            if (warnAt > 0 && count > 0 && count <= warnAt && !warnedLow) { chat("Te quedan " + count + " totem(s)."); warnedLow = true; }
            else if (count > warnAt) warnedLow = false;
        }

        if (offTotem) return;

        int slot = -1;
        // Barra rapida primero (0-8 en el inventario => 36-44 en el menu), luego el resto (9-35).
        for (int i = 0; i < 9 && slot < 0; i++) {
            if (p.getInventory().getStack(i).isOf(Items.TOTEM_OF_UNDYING)) slot = 36 + i;
        }
        for (int i = 9; i < 36 && slot < 0; i++) {
            if (p.getInventory().getStack(i).isOf(Items.TOTEM_OF_UNDYING)) slot = i;
        }
        if (slot < 0) return;

        // Boton 40 = intercambiar con la mano secundaria.
        mc.interactionManager.clickSlot(p.playerScreenHandler.syncId, slot, 40, SlotActionType.SWAP, p);
        wait = urgent ? 0 : (int) delay.value;
    }
}
