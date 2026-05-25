package icu.lyt0628.physics.api.math;

public interface Vector2Interface {
    float getX();

    float getY();

    Vector2Interface normalized();

    Vector2Interface scale(float v);

    float magnitude();
}
