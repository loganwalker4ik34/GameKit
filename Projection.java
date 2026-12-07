package dev.plumajb.gamekit.math;

/** First-person pinhole projection. fovDeg is the VERTICAL field of view. */
public final class Projection {
    private Projection() {}

    /** Returns {screenX, screenY} in pixels, or null when the point is behind the camera. */
    public static double[] worldToScreen(double camX, double camY, double camZ,
                                         double yawDeg, double pitchDeg, double fovDeg,
                                         double px, double py, double pz,
                                         double width, double height) {
        double yaw = Math.toRadians(yawDeg), pitch = Math.toRadians(pitchDeg);
        double fx = -Math.sin(yaw) * Math.cos(pitch), fy = -Math.sin(pitch), fz = Math.cos(yaw) * Math.cos(pitch);
        double rx = -Math.cos(yaw), ry = 0, rz = -Math.sin(yaw);
        double ux = ry * fz - rz * fy, uy = rz * fx - rx * fz, uz = rx * fy - ry * fx;
        double dx = px - camX, dy = py - camY, dz = pz - camZ;
        double z = dx * fx + dy * fy + dz * fz;
        if (z < 0.05) return null;
        double x = dx * rx + dy * ry + dz * rz;
        double y = dx * ux + dy * uy + dz * uz;
        double t = Math.tan(Math.toRadians(fovDeg) / 2.0);
        double aspect = width / height;
        double sx = width / 2.0 + (x / z) / (t * aspect) * (width / 2.0);
        double sy = height / 2.0 - (y / z) / t * (height / 2.0);
        return new double[] {sx, sy};
    }
}
