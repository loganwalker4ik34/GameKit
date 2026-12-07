package dev.plumajb.gamekit.module;

import dev.plumajb.gamekit.math.MoveMath;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.Vec3d;

public final class Speed extends Module {
    final Setting.Num speed = num("Speed", 0.30, 0.1, 1.0, 0.01);
    final Setting.Bool air = bool("Air strafe", true);

    Speed() { super("Speed", "Faster ground and air strafe", Category.MOVEMENT); }

    static int axis(boolean pos, boolean neg) { return (pos ? 1 : 0) - (neg ? 1 : 0); }

    @Override
    public void onTick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (mc.currentScreen != null || p.isTouchingWater() || p.isClimbing() || p.getAbilities().flying) return;
        if (!p.isOnGround() && !air.value) return;
        int fwd = axis(mc.options.forwardKey.isPressed(), mc.options.backKey.isPressed());
        int left = axis(mc.options.leftKey.isPressed(), mc.options.rightKey.isPressed());
        if (fwd == 0 && left == 0) return;
        double[] v = MoveMath.horizontal(p.getYaw(), fwd, left, speed.value);
        p.setVelocity(v[0], p.getVelocity().y, v[1]);
    }
}
