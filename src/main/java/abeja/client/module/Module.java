package abeja.client.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

public abstract class Module {
    protected final MinecraftClient mc = MinecraftClient.getInstance();
    public final String name;
    public final Category category;
    public final List<Setting> settings = new ArrayList<>();
    public boolean enabled;

    protected Module(String name, Category category) {
        this.name = name;
        this.category = category;
    }

    protected Setting.Num num(String n, double v, double min, double max, double inc) {
        Setting.Num s = new Setting.Num(n, v, min, max, inc);
        settings.add(s);
        return s;
    }

    protected Setting.Bool bool(String n, boolean v) {
        Setting.Bool s = new Setting.Bool(n, v);
        settings.add(s);
        return s;
    }

    /** Mensaje en el chat solo para ti (no se envia al servidor). */
    protected void chat(String msg) {
        if (mc.player != null) {
            mc.player.sendMessage(Text.literal("\u00A7b[" + name + "]\u00A7f " + msg), false);
        }
    }

    public void toggle() {
        enabled = !enabled;
        if (enabled) onEnable(); else onDisable();
    }

    public void disable() {
        if (enabled) {
            enabled = false;
            onDisable();
        }
    }

    public void onEnable() {}
    public void onDisable() {}
    public void onTick() {}
}
