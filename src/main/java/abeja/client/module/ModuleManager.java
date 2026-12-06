package abeja.client.module;

import abeja.client.modules.*;

import java.util.ArrayList;
import java.util.List;

public class ModuleManager {
    private static final List<Module> MODULES = new ArrayList<>();

    public static void init() {
        // Combate
        MODULES.add(new AutoTotem());
        // Movimiento
        MODULES.add(new ElytraFly());
        MODULES.add(new Glide());
        MODULES.add(new Jetpack());
        MODULES.add(new FastLadder());
        MODULES.add(new AutoJump());
        MODULES.add(new AutoSneak());
        MODULES.add(new Sprint());
        // Visual
        MODULES.add(new Fullbright());
        // Mundo
        MODULES.add(new Scaffold());
        // Misc
        MODULES.add(new AntiAFK());
        MODULES.add(new TeleportGuard());
    }

    public static List<Module> all() { return MODULES; }

    public static List<Module> in(Category c) {
        List<Module> out = new ArrayList<>();
        for (Module m : MODULES) if (m.category == c) out.add(m);
        return out;
    }
}
