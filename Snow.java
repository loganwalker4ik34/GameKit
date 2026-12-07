package dev.plumajb.gamekit.module;

import dev.plumajb.gamekit.math.SnowField;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public final class Snow extends Module {
    final Setting.Num density = num("Flakes", 140, 10, 600, 10);
    final Setting.Num speed = num("Speed", 1.0, 0.2, 3.0, 0.1);
    final Setting.Num size = num("Size", 2, 1, 4, 1);
    final Setting.Num wind = num("Wind", 0.4, -3, 3, 0.1);
    private final SnowField field = new SnowField();
    private long last;

    Snow() { super("Snow", "Falling snow overlay on the screen", Category.RENDER); enabled = true; }

    @Override
    public void onHud(DrawContext ctx, MinecraftClient mc) {
        float w = ctx.getScaledWindowWidth(), h = ctx.getScaledWindowHeight();
        long now = System.nanoTime();
        float dt = last == 0 ? 0.016f : Math.min(0.1f, (now - last) / 1e9f);
        last = now;
        field.ensureCount(density.intValue(), w, h);
        field.update(dt, w, h, (float) speed.value, (float) wind.value);
        int max = size.intValue();
        for (int i = 0; i < field.count(); i++) {
            int s = Math.max(1, Math.round(field.size(i) * max));
            int a = 120 + (int) (field.size(i) * 135);
            int x = (int) field.x(i), y = (int) field.y(i);
            ctx.fill(x, y, x + s, y + s, (a << 24) | 0xF4F8FF);
        }
    }
}
