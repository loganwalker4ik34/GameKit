package dev.plumajb.gamekit;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.util.Identifier;

import java.io.InputStream;

/**
 * Every call whose name or signature changed between 1.21.x releases lives here, so a failed build
 * is fixed in this one file. Written against the 1.21.9+ API shape (PlayerSkin, texture-name supplier);
 * NOT compiled against a real Minecraft build yet.
 */
public final class Compat {
    private Compat() {}

    public static long windowHandle(MinecraftClient mc) { return mc.getWindow().getHandle(); }

    public static int selectedSlot(PlayerInventory inv) { return inv.getSelectedSlot(); }

    /** Screen-handler slot index for a PlayerInventory index (0-8 hotbar, 9-35 main). */
    public static int screenSlot(int invIndex) { return invIndex < 9 ? 36 + invIndex : invIndex; }

    /** Texture identifier under which the TextureManager holds this player's skin. */
    public static Identifier skinTextureId(ClientPlayerEntity p) { return p.getSkin().body().texturePath(); }

    /** Loads assets/gamekit/skin.png from the mod jar into a GPU texture; null on failure. */
    public static NativeImageBackedTexture loadSkinTexture(MinecraftClient mc) {
        try (InputStream in = mc.getResourceManager()
                .getResource(Identifier.of("gamekit", "skin.png")).orElseThrow().getInputStream()) {
            NativeImage img = NativeImage.read(in);
            return new NativeImageBackedTexture(() -> "gamekit_skin", img);
        } catch (Exception e) {
            System.err.println("[gamekit] skin load failed: " + e);
            return null;
        }
    }
}
