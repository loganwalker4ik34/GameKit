package dev.plumajb.gamekit.math;

public final class MoveMath {
    private MoveMath() {}

    /**
     * Horizontal velocity (blocks/tick) for input axes. forward: +1 W / -1 S, left: +1 A / -1 D.
     * Returns {vx, vz}; zeros when there is no input.
     */
    public static double[] horizontal(double yawDeg, int forward, int left, double speed) {
        if (forward == 0 && left == 0) return new double[] {0, 0};
        double yaw = Math.toRadians(yawDeg);
        double sin = Math.sin(yaw), cos = Math.cos(yaw);
        double dx = -sin * forward + cos * left;
        double dz = cos * forward + sin * left;
        double len = Math.hypot(dx, dz);
        return new double[] {dx / len * speed, dz / len * speed};
    }
}
