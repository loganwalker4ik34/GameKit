package dev.plumajb.gamekit.module;

import dev.plumajb.gamekit.math.Aim;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public final class KillAura extends Module {
    final Setting.Num range = num("Range", 3.0, 1, 6, 0.1);
    final Setting.Num fov = num("FOV", 360, 10, 360, 5);
    final Setting.Num cooldown = num("Min cooldown", 0.95, 0, 1, 0.05);
    final Setting.Mode priority = mode("Priority", 0, "Distance", "Health");
    final Setting.Bool players = bool("Players", true);
    final Setting.Bool hostiles = bool("Hostile mobs", true);
    final Setting.Bool sight = bool("Line of sight", true);
    final Setting.Bool rotate = bool("Rotate", false);
    final Setting.Num rotateSpeed = num("Rotate speed", 25, 1, 90, 1);

    KillAura() { super("KillAura", "Attacks the best target in range", Category.COMBAT); }

    @Override
    public void onTick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (mc.world == null || mc.interactionManager == null || mc.currentScreen != null || !p.isAlive()) return;
        LivingEntity target = pick(mc, p);
        if (target == null) return;
        if (rotate.value) {
            Vec3d eye = p.getEyePos();
            Vec3d at = target.getPos().add(0, target.getHeight() * 0.6, 0);
            double dx = at.x - eye.x, dy = at.y - eye.y, dz = at.z - eye.z;
            p.setYaw((float) Aim.stepToward(p.getYaw(), Aim.yawTo(dx, dz), rotateSpeed.value));
            p.setPitch((float) Aim.stepToward(p.getPitch(), Aim.pitchTo(dx, dy, dz), rotateSpeed.value));
        }
        if (p.getAttackCooldownProgress(0.5f) < cooldown.value) return;
        mc.interactionManager.attackEntity(p, target);
        p.swingHand(Hand.MAIN_HAND);
    }

    private LivingEntity pick(MinecraftClient mc, ClientPlayerEntity p) {
        Vec3d eye = p.getEyePos();
        LivingEntity best = null;
        double bestScore = Double.MAX_VALUE;
        for (Entity e : mc.world.getEntities()) {
            if (!(e instanceof LivingEntity le) || le == p || !le.isAlive()) continue;
            boolean ok = (le instanceof PlayerEntity pe && !pe.isSpectator() && players.value)
                    || (le instanceof HostileEntity && hostiles.value);
            if (!ok) continue;
            Box b = le.getBoundingBox();
            double d = Aim.distToBox(eye.x, eye.y, eye.z, b.minX, b.minY, b.minZ, b.maxX, b.maxY, b.maxZ);
            if (d > range.value) continue;
            Vec3d mid = le.getPos().add(0, le.getHeight() * 0.5, 0);
            if (Aim.angularOffset(p.getYaw(), p.getPitch(), mid.x - eye.x, mid.y - eye.y, mid.z - eye.z)
                    > fov.value / 2.0) continue;
            if (sight.value && !p.canSee(le)) continue;
            double score = priority.index == 1 ? le.getHealth() : d;
            if (score < bestScore) { best = le; bestScore = score; }
        }
        return best;
    }
}
