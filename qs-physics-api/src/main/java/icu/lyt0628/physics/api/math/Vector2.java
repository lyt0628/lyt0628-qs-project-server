package icu.lyt0628.physics.api.math;

public interface Vector2 {
    float getX();
    float getY();
    Vector2 normalized();
    Vector2 scale(float v);
    float magnitude();
}
