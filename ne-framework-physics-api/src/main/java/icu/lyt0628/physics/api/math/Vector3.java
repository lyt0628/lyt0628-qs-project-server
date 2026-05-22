package icu.lyt0628.physics.api.math;

import lombok.*;

@Getter
@With
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public final class Vector3 {
    private float x;
    private float y;
    private float z;

    public static Vector3 up = new Vector3(0, 1, 0);
    public static Vector3 right = new Vector3(1, 0, 0);
    public static Vector3 forward = new Vector3(0, 0, 1);
    public static Vector3 down = new Vector3(0, -1, 0);
    public static Vector3 left = new Vector3(-1, 0, 0);
    public static Vector3 back = new Vector3(0, 0, -1);
    public static Vector3 zero = new Vector3();
    public static Vector3 one = new Vector3(1, 1, 1);


    public float distance(Vector3 other) {
        var fx = (x - other.getX());
        var xc = fx * fx;
        var fy = (y - other.getY());
        var yc = fy * fy;
        var fz = (z - other.getZ());
        var zc = fz * fz;

        return (float) Math.sqrt(xc + yc + zc);
    }


    public float angle(Vector3 other) {
        return 0f;
    }


    public float magnitude() {
        return (float) Math.sqrt(dot(this));
    }


    public float dot(Vector3 other) {
        return getX() * other.getX() + getY() * other.getY() + getZ() * other.getZ();
    }

    public Vector3 scale(float value) {
        return new Vector3(
                getX() * value,
                getY() * value,
                getZ() * value
        );
    }


    public Vector3 normalized() {

        var x = getX();
        var y = getY();
        var z =getZ();
        float norm = (float)((double)1.0F / Math.sqrt((double)(x * x + y * y + z * z)));
        x *= norm;
        y *= norm;
        z *= norm;

        return new Vector3(x, y ,z);
    }


    public Vector3 add(Vector3 other) {
        return new Vector3(
                getX() + other.getX(),
                getY() + other.getY(),
                getZ() + other.getZ()
        );
    }


    public Vector3 sub(Vector3 other) {
        return new Vector3(
                getX() - other.getX(),
                getY() - other.getY(),
                getZ() - other.getZ()
        );
    }


    public Vector3 cross(Vector3 other) {
        return new Vector3(
                getY() * other.getZ() - getZ() * other.getY(),
                other.getX() * getZ() - other.getZ() * getX(),
                getX() * other.getY() - getY() * other.getX()
        );
    }

    @Override
    public String toString() {
        return "(" +
                "x=" + x +
                ", y=" + y +
                ", z=" + z +
                ')';
    }
}
