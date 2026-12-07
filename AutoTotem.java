package dev.plumajb.gamekit.module;

import dev.plumajb.gamekit.Compat;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;

public final class AutoTotem extends Module {
    final Setting.Num health = num("Health below", 8, 1, 19, 1);
    final Setting.Num delay = num("Delay (ticks)", 2, 0, 20, 1);
    private int wait;

    AutoTotem() { super("AutoTotem", "Puts a totem in the offhand", Category.COMBAT); }

    @Override
    public void onTick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (mc.interactionManager == null || p.getHealth() > health.value) return;
        if (p.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) return;
        if (wait > 0) { wait--; return; }
        if (!p.currentScreenHandler.getCursorStack().isEmpty()) return;
        for (int i = 0; i < 36; i++) {
            if (p.getInventory().getStack(i).isOf(Items.TOTEM_OF_UNDYING)) {
                mc.interactionManager.clickSlot(p.playerScreenHandler.syncId, Compat.screenSlot(i), 40, SlotActionType.SWAP, p);
                wait = delay.intValue();
                return;
            }
        }
    }
}
