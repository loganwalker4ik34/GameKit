package dev.plumajb.gamekit.mixin;

import dev.plumajb.gamekit.module.ModuleManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayerInteractionManager.class)
public class InteractionManagerMixin {
    @Inject(method = "attackEntity", at = @At("HEAD"))
    private void gamekit$before(PlayerEntity player, Entity target, CallbackInfo ci) {
        ModuleManager.AUTO_MACE.beforeAttack(MinecraftClient.getInstance());
    }

    @Inject(method = "attackEntity", at = @At("RETURN"))
    private void gamekit$after(PlayerEntity player, Entity target, CallbackInfo ci) {
        ModuleManager.AUTO_MACE.afterAttack(MinecraftClient.getInstance());
    }
}
