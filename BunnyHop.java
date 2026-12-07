package dev.plumajb.gamekit.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;

public final class BunnyHop extends Module {
    BunnyHop() { super("BunnyHop", "Jumps automatically while moving", Category.MOVEMENT); }

    @Override
    public void onTick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        boolean moving = mc.options.forwardKey.isPressed() || mc.options.backKey.isPressed()
                || mc.options.leftKey.isPressed() || mc.options.rightKey.isPressed();
        if (moving && p.isOnGround() && mc.currentScreen == null && !p.isSneaking()) p.jump();
    }
}
