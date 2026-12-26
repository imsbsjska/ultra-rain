package fun.cataclysm.rain.gl;

import org.joml.Quaternionf;

public enum RotationAxis {
    POSITIVE_Y, POSITIVE_Z;

    public Quaternionf rotationDegrees(float degrees) {
        float rad = (float) Math.toRadians(degrees);
        return this == POSITIVE_Y ? new Quaternionf().rotationY(rad) : new Quaternionf().rotationZ(rad);
    }
}
