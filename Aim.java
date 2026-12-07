package dev.plumajb.gamekit.math;

/** Minecraft convention: yaw 0 = +Z, yaw 90 = -X; pitch positive = looking down; degrees. */
public final class Aim {
    private Aim() {}

    public static double wrap180(double a) {
        a %= 360.0;
        if (a >= 180.0) a -= 360.0;
        if (a < -180.0) a += 360.0;
        return a;
    }

    public static double yawTo(double dx, double dz) {
        return Math.toDegrees(Math.atan2(dz, dx)) - 90.0;
    }

    public static double pitchTo(double dx, double dy, double dz) {
        return -Math.toDegrees(Math.atan2(dy, Math.hypot(dx, dz)));
    }

    /** Moves current toward target by at most maxStep degrees along the shortest arc. */
    public static double stepToward(double current, double target, double maxStep) {
        double d = wrap180(target - current);
        if (Math.abs(d) <= maxStep) return current + d;
        return current + Math.copySign(maxStep, d);
    }

    /** Distance from point p to the closest point of an axis-aligned box. */
    public static double distToBox(double px, double py, double pz,
                                   double minX, double minY, double minZ,
                                   double maxX, double maxY, double maxZ) {
        double dx = px - Math.max(minX, Math.min(px, maxX));
        double dy = py - Math.max(minY, Math.min(py, maxY));
        double dz = pz - Math.max(minZ, Math.min(pz, maxZ));
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    /** Angle between the view direction and the direction to a target, in degrees. */
    public static double angularOffset(double yaw, double pitch, double dx, double dy, double dz) {
        double dyaw = Math.abs(wrap180(yawTo(dx, dz) - yaw));
        double dpitch = Math.abs(pitchTo(dx, dy, dz) - pitch);
        return Math.hypot(dyaw, dpitch);
    }
}
