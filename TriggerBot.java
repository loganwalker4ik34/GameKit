package dev.plumajb.gamekit.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;

public final class TriggerBot extends Module {
    final Setting.Num cooldown = num("Min cooldown", 0.95, 0, 1, 0.05);
    final Setting.Bool players = bool("Players", true);
    final Setting.Bool hostiles = bool("Hostile mobs", true);

    TriggerBot() { super("TriggerBot", "Attacks whatever the crosshair is on", Category.COMBAT); }

    @Override
    public void onTick(MinecraftClient mc) {
        if (mc.currentScreen != null || mc.interactionManager == null) return;
        if (!(mc.crosshairTarget instanceof EntityHitResult hit)) return;
        Entity e = hit.getEntity();
        if (!(e instanceof LivingEntity le) || !le.isAlive()) return;
        boolean ok = (e instanceof PlayerEntity && players.value) || (e instanceof HostileEntity && hostiles.value);
        if (!ok || mc.player.getAttackCooldownProgress(0.5f) < cooldown.value) return;
        mc.interactionManager.attackEntity(mc.player, e);
        mc.player.swingHand(Hand.MAIN_HAND);
    }
}
