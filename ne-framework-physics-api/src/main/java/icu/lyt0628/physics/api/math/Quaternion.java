package icu.lyt0628.physics.api.math;


public interface Quaternion {
    Vector3 getEulerAngle();
    float getX();
    float getY();
    float getZ();
    float getW();

    /**
     * 四元数乘法
     */
    Quaternion mul(Quaternion other);

    /**
     * 共轭四元素
     */
    Quaternion conjugate();

    Quaternion normalized();

    Vector3 rotate(Vector3 position);
}

