package dev.plumajb.gamekit.module;

import dev.plumajb.gamekit.math.Projection;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Vec3d;

public final class Esp extends Module {
    final Setting.Bool glow = bool("Glow outline", true);
    final Setting.Bool labels = bool("Labels", true);
    final Setting.Bool armor = bool("Show armor", true);
    final Setting.Bool durability = bool("Show durability", true);
    final Setting.Bool players = bool("Players", true);
    final Setting.Bool mobs = bool("Hostile mobs", false);
    final Setting.Num range = num("Range", 64, 8, 128, 1);

    private static final EquipmentSlot[] ARMOR = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET };
    private static final String[] TAG = {"H", "C", "L", "B"};

    Esp() { super("ESP", "Outline plus HP / armor labels", Category.RENDER); enabled = true; }

    private boolean wanted(Entity e, ClientPlayerEntity self) {
        if (e == self || !(e instanceof LivingEntity le) || !le.isAlive()) return false;
        if (self.distanceTo(e) > range.value) return false;
        if (e instanceof PlayerEntity) return players.value;
        return mobs.value && e instanceof HostileEntity;
    }

    public boolean shouldGlow(Entity e) {
        MinecraftClient mc = MinecraftClient.getInstance();
        return enabled && glow.value && mc.player != null && wanted(e, mc.player);
    }

    /** Example: "Steve  20.0/20 HP | AR 15 | H:363 C:528 L:489 B:429" (letters = remaining durability). */
    String describe(LivingEntity e) {
        StringBuilder sb = new StringBuilder(e.getName().getString()).append("  ")
                .append(String.format("%.1f/%.0f HP", e.getHealth(), e.getMaxHealth()));
        if (e.getAbsorptionAmount() > 0) sb.append(String.format(" +%.0f", e.getAbsorptionAmount()));
        if (armor.value) sb.append(" | AR ").append(e.getArmor());
        if (durability.value) {
            StringBuilder d = new StringBuilder();
            for (int i = 0; i < 4; i++) {
                ItemStack s = e.getEquippedStack(ARMOR[i]);
                if (s.isEmpty() || !s.isDamageable()) continue;
                if (d.length() > 0) d.append(' ');
                d.append(TAG[i]).append(':').append(s.getMaxDamage() - s.getDamage());
            }
            if (d.length() > 0) sb.append(" | ").append(d);
        }
        return sb.toString();
    }

    /** First-person only; uses the FOV option, so sprint or potion FOV changes make labels drift slightly. */
    @Override
    public void onHud(DrawContext ctx, MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (!labels.value || mc.world == null || mc.options.hudHidden) return;
        double w = ctx.getScaledWindowWidth(), h = ctx.getScaledWindowHeight();
        double fov = mc.options.getFov().getValue();
        Vec3d cam = p.getEyePos();
        for (Entity e : mc.world.getEntities()) {
            if (!wanted(e, p)) continue;
            double[] s = Projection.worldToScreen(cam.x, cam.y, cam.z, p.getYaw(), p.getPitch(), fov,
                    e.getX(), e.getY() + e.getHeight() + 0.35, e.getZ(), w, h);
            if (s == null || s[0] < -200 || s[0] > w + 200 || s[1] < -50 || s[1] > h + 50) continue;
            String text = describe((LivingEntity) e);
            int tw = mc.textRenderer.getWidth(text);
            int x = (int) s[0] - tw / 2, y = (int) s[1] - 10;
            ctx.fill(x - 2, y - 1, x + tw + 2, y + 9, 0x90000000);
            ctx.drawText(mc.textRenderer, text, x, y, 0xFFFFFFFF, true);
        }
    }
}
