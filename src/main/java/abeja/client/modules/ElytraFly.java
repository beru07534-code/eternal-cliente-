package abeja.client.modules;

import abeja.client.module.Category;
import abeja.client.module.Module;
import abeja.client.module.Setting;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.util.math.Vec3d;

// ElytraFly estilo Meteor: aceleracion suave, quedarse quieto en el aire y despegue automatico.
public class ElytraFly extends Module {
    private final Setting.Num speed = num("Speed", 1.0, 0.1, 5.0, 0.1);
    private final Setting.Num accel = num("Acceleration", 0.15, 0.02, 1.0, 0.01);
    private final Setting.Num upSpeed = num("Up Speed", 0.6, 0.1, 3.0, 0.1);
    private final Setting.Num downSpeed = num("Down Speed", 0.8, 0.1, 3.0, 0.1);
    private final Setting.Num fall = num("Fall Speed", 0.0, 0.0, 0.5, 0.01);
    private final Setting.Bool hover = bool("Hover When Idle", true);
    private final Setting.Bool autoTakeoff = bool("Auto Takeoff", true);

    private double cur;
    private double lastY = Double.NaN;
    private double lastTarget;
    private boolean hadTarget;
    private double bias;
    private int ticks;
    private Double anchorY;   // altura a la que te quedaste quieto

    public ElytraFly() { super("ElytraFly", Category.MOVEMENT); }

    @Override
    public void onEnable() { reset(); }

    private void reset() {
        cur = 0; bias = 0; hadTarget = false; lastY = Double.NaN; anchorY = null;
    }

    @Override
    public void onTick() {
        ClientPlayerEntity p = mc.player;
        if (p == null) return;
        ticks++;
        double dy = Double.isNaN(lastY) ? 0 : p.getY() - lastY;
        lastY = p.getY();

        if (!p.isGliding()) {
            reset();
            lastY = p.getY();
            boolean hasElytra = p.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA);
            if (autoTakeoff.value && hasElytra && !p.isOnGround() && p.getVelocity().y < -0.02 && ticks % 2 == 0
                    && mc.getNetworkHandler() != null) {
                mc.getNetworkHandler().sendPacket(
                        new ClientCommandC2SPacket(p, ClientCommandC2SPacket.Mode.START_FALL_FLYING));
            }
            return;
        }

        boolean jump = mc.options.jumpKey.isPressed();
        boolean sneak = mc.options.sneakKey.isPressed();
        double fwd = (mc.options.forwardKey.isPressed() ? 1 : 0) - (mc.options.backKey.isPressed() ? 1 : 0);
        double str = (mc.options.leftKey.isPressed() ? 1 : 0) - (mc.options.rightKey.isPressed() ? 1 : 0);
        double mag = Math.sqrt(fwd * fwd + str * str);
        Vec3d v = p.getVelocity();

        double tx, tz;
        if (mag > 0.05) {
            cur = Math.min(cur + accel.value, speed.value);
            double r = Math.toRadians(p.getYaw());
            tx = ((-Math.sin(r) * fwd + Math.cos(r) * str) / mag) * cur;
            tz = ((Math.cos(r) * fwd + Math.sin(r) * str) / mag) * cur;
        } else if (hover.value) {
            cur = Math.max(cur - accel.value * 2, 0);
            tx = v.x * 0.6;
            tz = v.z * 0.6;
        } else {
            tx = v.x;
            tz = v.z;
        }

        double f = fall.value < 0.02 ? 0 : fall.value;
        double ty = jump ? upSpeed.value : sneak ? -downSpeed.value : -f;
        boolean moving = mag > 0.05;
        boolean onGround = p.isOnGround();
        if (onGround) anchorY = null;
        double pitch = Math.toRadians(p.getPitch());
        // El juego aplica su gravedad de elytra despues de nuestra velocidad: se compensa.
        double comp = 0.08 * (1.0 - 0.75 * Math.pow(Math.cos(pitch), 2));
        double push;
        if (hover.value && !moving && !jump && !sneak && !onGround) {
            // Totalmente quieto: clava la altura. Guarda la altura al parar y corrige hacia ella.
            if (anchorY == null) anchorY = p.getY();
            double err = anchorY - p.getY();
            hadTarget = false;
            bias = 0;
            push = Math.max(-0.6, Math.min(0.6, err * 0.6)) + comp;
        } else if ((hover.value || jump || sneak) && !onGround) {
            anchorY = null;
            if (hadTarget) {
                bias = Math.max(-0.6, Math.min(0.6, bias + (lastTarget - dy) * 0.8));
            }
            lastTarget = ty;
            hadTarget = true;
            push = ty + comp + bias;
        } else {
            anchorY = null;
            hadTarget = false;
            push = v.y;
        }
        p.setVelocity(tx, push, tz);
    }
}
