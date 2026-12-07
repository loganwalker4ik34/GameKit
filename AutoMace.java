package dev.plumajb.gamekit.module;

import dev.plumajb.gamekit.Compat;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;

/** Swaps a mace from anywhere in the inventory into the held slot for one attack, then swaps it back. */
public final class AutoMace extends Module {
    final Setting.Num minFall = num("Min fall", 5, 1, 30, 0.5);

    private int swappedScreenSlot = -1;
    private int swappedHotbar = -1;

    AutoMace() { super("AutoMace", "Mace hit from inventory when falling", Category.COMBAT); enabled = true; }

    /** Called by the attackEntity mixin before every attack, manual or from KillAura. */
    public void beforeAttack(MinecraftClient mc) {
        swappedScreenSlot = -1;
        ClientPlayerEntity p = mc.player;
        if (!enabled || p == null || mc.interactionManager == null) return;
        if (p.isOnGround() || p.fallDistance < minFall.value) return;
        if (p.getMainHandStack().isOf(Items.MACE)) return;
        if (!p.currentScreenHandler.getCursorStack().isEmpty()) return;
        int hotbar = Compat.selectedSlot(p.getInventory());
        for (int i = 0; i < 36; i++) {
            if (p.getInventory().getStack(i).isOf(Items.MACE)) {
                swappedScreenSlot = Compat.screenSlot(i);
                swappedHotbar = hotbar;
                mc.interactionManager.clickSlot(p.playerScreenHandler.syncId, swappedScreenSlot, hotbar, SlotActionType.SWAP, p);
                return;
            }
        }
    }

    public void afterAttack(MinecraftClient mc) {
        if (swappedScreenSlot < 0 || mc.player == null || mc.interactionManager == null) return;
        mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, swappedScreenSlot,
                swappedHotbar, SlotActionType.SWAP, mc.player);
        swappedScreenSlot = -1;
    }
}
