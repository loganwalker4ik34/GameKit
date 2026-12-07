package dev.plumajb.gamekit;

import dev.plumajb.gamekit.gui.ClickGui;
import dev.plumajb.gamekit.module.ModuleManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import org.lwjgl.glfw.GLFW;

public final class GameKit implements ClientModInitializer {
    /** Menu key: Right Shift (left shift is sneak). */
    public static final int MENU_KEY = GLFW.GLFW_KEY_RIGHT_SHIFT;
    private boolean menuWasDown;

    @Override
    public void onInitializeClient() {
        ModuleManager.load();
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            boolean down = GLFW.glfwGetKey(Compat.windowHandle(mc), MENU_KEY) == GLFW.GLFW_PRESS;
            if (down && !menuWasDown && !ClickGui.isCapturingKey()) {
                if (mc.currentScreen == null && mc.player != null) mc.setScreen(new ClickGui());
                else if (mc.currentScreen instanceof ClickGui) mc.setScreen(null);
            }
            menuWasDown = down;
            ModuleManager.tick(mc);
        });
        HudRenderCallback.EVENT.register((ctx, tickCounter) ->
                ModuleManager.renderHud(ctx, net.minecraft.client.MinecraftClient.getInstance()));
        ClientLifecycleEvents.CLIENT_STOPPING.register(mc -> ModuleManager.save());
    }
}
