package dev.plumajb.gamekit.gui;

import dev.plumajb.gamekit.Compat;
import dev.plumajb.gamekit.module.Category;
import dev.plumajb.gamekit.module.Hud;
import dev.plumajb.gamekit.module.Module;
import dev.plumajb.gamekit.module.ModuleManager;
import dev.plumajb.gamekit.module.Setting;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.EnumMap;
import java.util.Map;

/**
 * Cheat-style menu: one panel per category. Left click toggles a module, right click expands its settings
 * (toggle / slider / mode / key bind). Mouse and key state are polled from GLFW inside render() so the screen
 * does not depend on the input-event signatures that changed between 1.21.x versions.
 */
public final class ClickGui extends Screen {
    private static final int PW = 118, HEAD = 17, ROW = 15, SROW = 13, GAP = 6;
    private static final int BG = 0xE0121220, BG_ON = 0xE01C2440, BG_SET = 0xE00A0A14, HOVER = 0x22FFFFFF;
    private static final int TEXT = 0xFFFFFFFF, TEXT_DIM = 0xFFA8A8BC;

    private static Module listening;
    private static final Map<Category, Module> expanded = new EnumMap<>(Category.class);

    private boolean lmbWas, rmbWas;
    private Setting.Num dragging;
    private int dragX;
    private final boolean[] prevKey = new boolean[GLFW.GLFW_KEY_LAST + 1];

    public ClickGui() { super(Text.literal("GameKit")); }

    public static boolean isCapturingKey() { return listening != null; }

    @Override public boolean shouldPause() { return false; }
    @Override public boolean shouldCloseOnEsc() { return listening == null; }
    @Override public void removed() { listening = null; dragging = null; ModuleManager.save(); }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        long win = Compat.windowHandle(client);
        boolean lmb = GLFW.glfwGetMouseButton(win, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        boolean rmb = GLFW.glfwGetMouseButton(win, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
        boolean lClick = lmb && !lmbWas, rClick = rmb && !rmbWas;
        lmbWas = lmb; rmbWas = rmb;
        if (dragging != null && !lmb) { dragging = null; ModuleManager.save(); }

        ctx.fillGradient(0, 0, width, height, 0xB0070710, 0xD0101A30);
        pollBindKey(win);

        Category[] cats = Category.values();
        int totalW = cats.length * (PW + GAP) - GAP, x0 = (width - totalW) / 2, y0 = 26;
        String title = "GameKit";
        int tx = (width - textRenderer.getWidth(title)) / 2;
        for (int i = 0; i < title.length(); i++) {
            String c = String.valueOf(title.charAt(i));
            ctx.drawText(textRenderer, c, tx, 8, Hud.accent(i * 0.6), true);
            tx += textRenderer.getWidth(c);
        }
        String hint = "LMB toggle  |  RMB settings  |  Right Shift close";
        ctx.drawText(textRenderer, hint, (width - textRenderer.getWidth(hint)) / 2, 17, TEXT_DIM, false);

        String tooltip = null;
        for (int ci = 0; ci < cats.length; ci++) {
            Category cat = cats[ci];
            int x = x0 + ci * (PW + GAP), y = y0;
            ctx.fillGradient(x, y, x + PW, y + HEAD, Hud.accent(ci * 0.9), 0xFF2A2A48);
            ctx.drawText(textRenderer, cat.label, x + (PW - textRenderer.getWidth(cat.label)) / 2, y + 4, TEXT, true);
            y += HEAD;
            for (Module m : ModuleManager.ALL) {
                if (m.category != cat) continue;
                boolean hov = inside(mx, my, x, y, PW, ROW);
                ctx.fill(x, y, x + PW, y + ROW, m.enabled ? BG_ON : BG);
                if (hov) { ctx.fill(x, y, x + PW, y + ROW, HOVER); tooltip = m.description; }
                if (m.enabled) ctx.fill(x, y, x + 2, y + ROW, Hud.accent(y * 0.02));
                ctx.drawText(textRenderer, m.name, x + 7, y + 4, m.enabled ? TEXT : TEXT_DIM, false);
                boolean open = expanded.get(cat) == m;
                ctx.drawText(textRenderer, open ? "-" : "+", x + PW - 10, y + 4, TEXT_DIM, false);
                if (hov && lClick) { m.toggle(); ModuleManager.save(); }
                if (hov && rClick) { if (open) expanded.remove(cat); else expanded.put(cat, m); }
                y += ROW;
                if (open) y = drawSettings(ctx, m, x, y, mx, my, lClick, lmb);
            }
            ctx.fill(x, y, x + PW, y + 1, Hud.accent(ci * 0.9));
        }
        if (tooltip != null) ctx.drawText(textRenderer, tooltip, (width - textRenderer.getWidth(tooltip)) / 2, height - 14, TEXT, true);
    }

    private int drawSettings(DrawContext ctx, Module m, int x, int y, int mx, int my, boolean lClick, boolean lmb) {
        for (Setting s : m.settings) {
            boolean hov = inside(mx, my, x, y, PW, SROW);
            ctx.fill(x, y, x + PW, y + SROW, BG_SET);
            String label = s.name, value;
            if (s instanceof Setting.Bool b) {
                value = b.value ? "ON" : "OFF";
                if (b.value) ctx.fill(x + 2, y + 1, x + 4, y + SROW - 1, Hud.accent(y * 0.02));
                if (hov && lClick) { b.value = !b.value; ModuleManager.save(); }
            } else if (s instanceof Setting.Num n) {
                double f = (n.value - n.min) / (n.max - n.min);
                ctx.fill(x + 2, y + 1, x + 2 + (int) ((PW - 4) * f), y + SROW - 1, 0x704060FF);
                value = n.step >= 1 ? String.valueOf(n.intValue()) : String.format("%.2f", n.value);
                if (hov && lClick) { dragging = n; dragX = x; }
                if (dragging == n && lmb) n.setClamped(n.min + Math.max(0, Math.min(1, (mx - (dragX + 2.0)) / (PW - 4.0))) * (n.max - n.min));
            } else {
                Setting.Mode md = (Setting.Mode) s;
                value = md.current();
                if (hov && lClick) { md.next(); ModuleManager.save(); }
            }
            if (hov) ctx.fill(x, y, x + PW, y + SROW, HOVER);
            ctx.drawText(textRenderer, label, x + 8, y + 3, TEXT_DIM, false);
            ctx.drawText(textRenderer, value, x + PW - 6 - textRenderer.getWidth(value), y + 3, TEXT, false);
            y += SROW;
        }
        boolean hov = inside(mx, my, x, y, PW, SROW);
        ctx.fill(x, y, x + PW, y + SROW, BG_SET);
        if (hov) ctx.fill(x, y, x + PW, y + SROW, HOVER);
        String bind = listening == m ? "press a key..." : keyName(m.key);
        ctx.drawText(textRenderer, "Bind", x + 8, y + 3, TEXT_DIM, false);
        ctx.drawText(textRenderer, bind, x + PW - 6 - textRenderer.getWidth(bind), y + 3, listening == m ? 0xFFFFD060 : TEXT, false);
        if (hov && lClick) {
            listening = m;
            long win = Compat.windowHandle(client);
            for (int k = 32; k < prevKey.length; k++) prevKey[k] = GLFW.glfwGetKey(win, k) == GLFW.GLFW_PRESS;
        }
        return y + SROW;
    }

    private void pollBindKey(long win) {
        if (listening == null) return;
        for (int k = 32; k < prevKey.length; k++) {
            boolean down = GLFW.glfwGetKey(win, k) == GLFW.GLFW_PRESS;
            if (down && !prevKey[k]) {
                if (k != GLFW.GLFW_KEY_ESCAPE) listening.key = (k == GLFW.GLFW_KEY_BACKSPACE || k == GLFW.GLFW_KEY_DELETE) ? -1 : k;
                listening = null;
                ModuleManager.save();
                break;
            }
            prevKey[k] = down;
        }
    }

    private static boolean inside(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    static String keyName(int key) {
        if (key < 0) return "NONE";
        if (key >= GLFW.GLFW_KEY_F1 && key <= GLFW.GLFW_KEY_F12) return "F" + (key - GLFW.GLFW_KEY_F1 + 1);
        switch (key) {
            case GLFW.GLFW_KEY_SPACE: return "SPACE";
            case GLFW.GLFW_KEY_TAB: return "TAB";
            case GLFW.GLFW_KEY_ENTER: return "ENTER";
            case GLFW.GLFW_KEY_LEFT_SHIFT: return "L-SHIFT";
            case GLFW.GLFW_KEY_RIGHT_SHIFT: return "R-SHIFT";
            case GLFW.GLFW_KEY_LEFT_CONTROL: return "L-CTRL";
            case GLFW.GLFW_KEY_RIGHT_CONTROL: return "R-CTRL";
            case GLFW.GLFW_KEY_LEFT_ALT: return "L-ALT";
            case GLFW.GLFW_KEY_RIGHT_ALT: return "R-ALT";
            case GLFW.GLFW_KEY_UP: return "UP";
            case GLFW.GLFW_KEY_DOWN: return "DOWN";
            case GLFW.GLFW_KEY_LEFT: return "LEFT";
            case GLFW.GLFW_KEY_RIGHT: return "RIGHT";
            default: break;
        }
        String n = GLFW.glfwGetKeyName(key, 0);
        return n != null ? n.toUpperCase() : "KEY " + key;
    }
}
