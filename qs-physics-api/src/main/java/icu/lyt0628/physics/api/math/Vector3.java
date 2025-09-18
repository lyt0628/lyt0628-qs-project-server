package icu.lyt0628.physics.api.math;



public interface Vector3 {
    float getX();
    float getY();
    float getZ();
    Vector3 withX(float value);
    Vector3 withY(float value);
    Vector3 withZ(float value);

    float distance(Vector3 other);
    Vector3 normalized();
    Vector3 scale(float value);
    float dot(Vector3 other);
    Vector3 add(Vector3 other);
    Vector3 sub(Vector3 other);
    Vector3 cross(Vector3 other);
    float angle(Vector3 other);
    float magnitude();

}
