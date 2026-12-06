package abeja.client.gui;

import abeja.client.module.Category;
import abeja.client.module.Module;
import abeja.client.module.ModuleManager;
import abeja.client.module.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

// Menu en columnas: una por categoria. Clic izquierdo activa, clic derecho abre los ajustes.
// En un ajuste: clic izquierdo sube o cambia, clic derecho baja. Right Shift o Esc cierran.
// Los clics y la tecla se leen directamente de GLFW: asi no dependen de las firmas de
// mouseClicked/keyPressed, que cambiaron en 1.21.9.
public class ClickGuiScreen extends Screen {
    private static final int ACCENT = 0xFF5FA8BA;
    private static final int HEADER = 0xF0A8ADB3;
    private static final int ROW_H = 14, SET_H = 12, HEAD_H = 16, GAP = 6, TOP = 36;

    private record Hit(int x, int y, int w, int h, Module m, Setting s) {}

    private final Set<Module> open = new HashSet<>();
    private final List<Hit> hits = new ArrayList<>();
    private boolean inited, prevL, prevR, prevShift;

    public ClickGuiScreen() { super(Text.literal("Eternal Cliente")); }

    @Override
    public boolean shouldPause() { return false; }

    private void poll(int mx, int my) {
        long w = MinecraftClient.getInstance().getWindow().getHandle();
        boolean l = GLFW.glfwGetMouseButton(w, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        boolean r = GLFW.glfwGetMouseButton(w, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
        boolean s = GLFW.glfwGetKey(w, GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS;
        if (!inited) {            // evita contar como pulsacion la tecla que abrio el menu
            inited = true;
            prevL = l; prevR = r; prevShift = s;
            return;
        }
        if (l && !prevL) click(mx, my, 0);
        if (r && !prevR) click(mx, my, 1);
        boolean closeNow = s && !prevShift;
        prevL = l; prevR = r; prevShift = s;
        if (closeNow) close();
    }

    private void click(int mx, int my, int button) {
        for (Hit h : hits) {
            if (mx >= h.x() && mx < h.x() + h.w() && my >= h.y() && my < h.y() + h.h()) {
                if (h.s() != null) {
                    h.s().step(button == 1 ? -1 : 1);
                } else if (button == 1) {
                    if (!open.remove(h.m())) open.add(h.m());
                } else {
                    h.m().toggle();
                }
                return;
            }
        }
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        poll(mx, my);
        c.fill(0, 0, width, height, 0x55000000);
        hits.clear();
        // Barra de arriba: logo + nombre.
        Logo.draw(c, 8, 4, 0xFFEDEDED);
        c.drawText(textRenderer, "Eternal Cliente", 8 + Logo.W / 2 + 8, 14, 0xFFEDEDED, true);

        Category[] cats = Category.values();
        int colW = Math.max(78, Math.min(112, (width - 8 - GAP * (cats.length - 1)) / cats.length));
        int total = cats.length * colW + (cats.length - 1) * GAP;
        int x0 = Math.max(4, (width - total) / 2);

        for (int i = 0; i < cats.length; i++) {
            int x = x0 + i * (colW + GAP);
            int y = TOP;
            c.fill(x, y, x + colW, y + HEAD_H, HEADER);
            c.drawText(textRenderer, cats[i].title, x + 4, y + 4, 0xFF1E2226, false);
            y += HEAD_H;

            for (Module m : ModuleManager.in(cats[i])) {
                boolean hover = mx >= x && mx < x + colW && my >= y && my < y + ROW_H;
                int bg = m.enabled ? ACCENT : (hover ? 0xE0242B33 : 0xD00F171B);
                c.fill(x, y, x + colW, y + ROW_H, bg);
                c.drawText(textRenderer, m.name, x + 4, y + 3, 0xFFFFFFFF, true);
                if (!m.settings.isEmpty()) {
                    c.drawText(textRenderer, "+", x + colW - 10, y + 3, 0xFFFFFFFF, true);
                }
                hits.add(new Hit(x, y, colW, ROW_H, m, null));
                y += ROW_H;

                if (open.contains(m)) {
                    for (Setting s : m.settings) {
                        c.fill(x, y, x + colW, y + SET_H, 0xF00E0E16);
                        c.drawText(textRenderer, s.name, x + 8, y + 2, 0xFF8E8EA6, false);
                        String v = s.display();
                        c.drawText(textRenderer, v, x + colW - 4 - textRenderer.getWidth(v), y + 2, 0xFFE6E6F2, false);
                        hits.add(new Hit(x, y, colW, SET_H, m, s));
                        y += SET_H;
                    }
                }
            }
        }
    }
}
