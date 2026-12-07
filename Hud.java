package dev.plumajb.gamekit.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.List;

public final class Hud extends Module {
    final Setting.Bool watermark = bool("Watermark", true);
    final Setting.Bool arrayList = bool("Module list", true);

    Hud() { super("HUD", "Watermark and list of active modules", Category.RENDER); enabled = true; }

    public static int accent(double phase) {
        double t = (Math.sin(System.nanoTime() / 6e8 + phase) + 1) / 2;
        int r = (int) (150 + (60 - 150) * t), g = (int) (90 + (200 - 90) * t), b = (int) (255 + (255 - 255) * t);
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }

    @Override
    public void onHud(DrawContext ctx, MinecraftClient mc) {
        if (mc.options.hudHidden) return;
        if (watermark.value) {
            String t = "GameKit";
            int x = 4;
            ctx.fill(2, 2, 6 + mc.textRenderer.getWidth(t) + 2, 14, 0x90000000);
            for (int i = 0; i < t.length(); i++) {
                String c = String.valueOf(t.charAt(i));
                ctx.drawText(mc.textRenderer, c, x, 4, accent(i * 0.5), true);
                x += mc.textRenderer.getWidth(c);
            }
        }
        if (arrayList.value) {
            List<Module> on = new ArrayList<>();
            for (Module m : dev.plumajb.gamekit.module.ModuleManager.ALL) if (m.enabled && m != this) on.add(m);
            on.sort((a, b) -> mc.textRenderer.getWidth(b.name) - mc.textRenderer.getWidth(a.name));
            int y = 3, w = ctx.getScaledWindowWidth();
            for (int i = 0; i < on.size(); i++) {
                String n = on.get(i).name;
                int tw = mc.textRenderer.getWidth(n);
                ctx.fill(w - tw - 6, y - 1, w - 2, y + 9, 0x80000000);
                ctx.fill(w - 2, y - 1, w, y + 9, accent(i * 0.4));
                ctx.drawText(mc.textRenderer, n, w - tw - 4, y, accent(i * 0.4), true);
                y += 10;
            }
        }
    }
}
