package dev.plumajb.gamekit.module;

import dev.plumajb.gamekit.Compat;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** Replaces the local player's skin texture with assets/gamekit/skin.png (1024x1024, 16 texels per skin pixel). Local view only. */
public final class SkinChanger extends Module {
    private NativeImageBackedTexture ours;

    SkinChanger() { super("SkinChanger", "Your skin becomes the custom 1024x1024 skin", Category.RENDER); }

    @Override
    public void onTick(MinecraftClient mc) {
        if (ours == null) {
            ours = Compat.loadSkinTexture(mc);
            if (ours == null) { setEnabled(false); return; }
        }
        Identifier id = Compat.skinTextureId(mc.player);
        TextureManager tm = mc.getTextureManager();
        if (id != null && tm.getTexture(id) != ours) tm.registerTexture(id, ours);
    }

    @Override
    public void onDisable() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player != null) mc.player.sendMessage(Text.literal("[GameKit] The original skin comes back after you rejoin the world."), false);
    }
}
