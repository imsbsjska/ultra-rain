package fun.cataclysm.rain.gl;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.Arrays;

/** Collects quads (x, y, z, r, g, b, a) and stores them as triangles. */
public final class QuadBuffer {
    private static final int STRIDE = 7;
    float[] data = new float[1 << 16];
    int size;
    private final float[] quad = new float[4 * STRIDE];
    private int corner;
    private final Vector3f tmp = new Vector3f();

    public QuadBuffer vertex(Matrix4f m, float x, float y, float z) {
        m.transformPosition(x, y, z, tmp);
        int o = corner * STRIDE;
        quad[o] = tmp.x;
        quad[o + 1] = tmp.y;
        quad[o + 2] = tmp.z;
        return this;
    }

    public void color(float r, float g, float b, float a) {
        int o = corner * STRIDE;
        quad[o + 3] = r;
        quad[o + 4] = g;
        quad[o + 5] = b;
        quad[o + 6] = a;
        if (++corner < 4) return;
        corner = 0;
        if (size + 6 * STRIDE > data.length) data = Arrays.copyOf(data, data.length * 2);
        for (int i : new int[]{0, 1, 2, 0, 2, 3}) {
            System.arraycopy(quad, i * STRIDE, data, size, STRIDE);
            size += STRIDE;
        }
    }

    void clear() {
        size = 0;
        corner = 0;
    }
}
