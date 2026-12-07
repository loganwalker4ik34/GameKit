package dev.plumajb.gamekit.module;

import dev.plumajb.gamekit.math.MoveMath;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;

public final class Flight extends Module {
    final Setting.Num horizontal = num("Horizontal", 0.5, 0.1, 3.0, 0.05);
    final Setting.Num vertical = num("Vertical", 0.4, 0.1, 2.0, 0.05);

    Flight() { super("Flight", "Free flight with jump / sneak for up / down", Category.MOVEMENT); }

    @Override
    public void onTick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (mc.currentScreen != null) return;
        int fwd = Speed.axis(mc.options.forwardKey.isPressed(), mc.options.backKey.isPressed());
        int left = Speed.axis(mc.options.leftKey.isPressed(), mc.options.rightKey.isPressed());
        double[] v = MoveMath.horizontal(p.getYaw(), fwd, left, horizontal.value);
        double vy = Speed.axis(mc.options.jumpKey.isPressed(), mc.options.sneakKey.isPressed()) * vertical.value;
        p.setVelocity(v[0], vy, v[1]);
        p.fallDistance = 0;
    }
}
