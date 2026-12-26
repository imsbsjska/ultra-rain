package fun.cataclysm.rain.gl;

import org.joml.Matrix4f;
import org.joml.Quaternionf;

import java.util.ArrayDeque;
import java.util.Deque;

public final class MatrixStack {
    private final Deque<Matrix4f> stack = new ArrayDeque<>();
    private Matrix4f current = new Matrix4f();

    public void push() {
        stack.push(current);
        current = new Matrix4f(current);
    }

    public void pop() { current = stack.pop(); }
    public void translate(double x, double y, double z) { current.translate((float) x, (float) y, (float) z); }
    public void multiply(Quaternionf q) { current.rotate(q); }
    public Entry peek() { return new Entry(current); }

    public record Entry(Matrix4f getPositionMatrix) {
    }
}
