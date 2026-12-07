package dev.plumajb.gamekit.math;

import java.util.Random;

/** Pure particle state for falling snow; screen units are whatever the caller passes in. */
public final class SnowField {
    private float[] x = new float[0], y = new float[0], fall = new float[0], phase = new float[0], size = new float[0];
    private final Random rng = new Random(0x5EED);
    private float time;

    public int count() { return x.length; }
    public float x(int i) { return x[i]; }
    public float y(int i) { return y[i]; }
    /** 0..1, relative flake size (bigger = nearer and faster). */
    public float size(int i) { return size[i]; }

    public void ensureCount(int n, float w, float h) {
        if (n == x.length) return;
        int old = x.length;
        x = java.util.Arrays.copyOf(x, n); y = java.util.Arrays.copyOf(y, n); fall = java.util.Arrays.copyOf(fall, n);
        phase = java.util.Arrays.copyOf(phase, n); size = java.util.Arrays.copyOf(size, n);
        for (int i = old; i < n; i++) spawn(i, w, h, true);
    }

    private void spawn(int i, float w, float h, boolean anywhere) {
        x[i] = rng.nextFloat() * w;
        y[i] = anywhere ? rng.nextFloat() * h : -4f;
        size[i] = 0.3f + rng.nextFloat() * 0.7f;
        fall[i] = 0.4f + size[i] * 0.9f;
        phase[i] = rng.nextFloat() * 6.2831f;
    }

    /** dt in seconds; speed is a multiplier (1 = about 40 units/s for the biggest flakes); wind in units/s. */
    public void update(float dt, float w, float h, float speed, float wind) {
        time += dt;
        for (int i = 0; i < x.length; i++) {
            y[i] += fall[i] * speed * 40f * dt;
            x[i] += (wind * 20f + (float) Math.sin(time * 1.3f + phase[i]) * 8f) * dt * (0.5f + size[i]);
            if (y[i] > h) spawn(i, w, h, false);
            if (x[i] < -4f) x[i] += w + 8f;
            if (x[i] > w + 4f) x[i] -= w + 8f;
        }
    }
}
