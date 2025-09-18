package icu.lyt0628.physics.api.math;

import lombok.*;

@Getter
@With
@AllArgsConstructor
@ToString
@EqualsAndHashCode
public class QuaternionImpl implements Quaternion{
    private float x;
    private float y;
    private float z;
    private float w;

    public QuaternionImpl(){
        x = 0;
        y = 0;
        z = 0;
        w = 1;
    }

    public static Quaternion euler(Vector3 v){
        return euler(v.getX(), v.getY(), v.getZ());
    }

    /**
     * 按Unity的欧拉角顺序（ZXY，Yaw-Pitch-Roll）生成四元数
     * x: 绕X轴旋转（Pitch）
     * y: 绕Y轴旋转（Yaw）
     * z: 绕Z轴旋转（Roll）
     */
    public static Quaternion euler(float x, float y, float z){
        // Unity的欧拉角顺序是Z（Roll），X（Pitch），Y（Yaw）
        // 先将角度/弧度都视为弧度
        float halfX = x * 0.5f;
        float halfY = y * 0.5f;
        float halfZ = z * 0.5f;

        float sinX = (float)Math.sin(halfX);
        float cosX = (float)Math.cos(halfX);
        float sinY = (float)Math.sin(halfY);
        float cosY = (float)Math.cos(halfY);
        float sinZ = (float)Math.sin(halfZ);
        float cosZ = (float)Math.cos(halfZ);

        // Unity: Quaternion q = Quaternion.AngleAxis(z, Vector3.forward) * Quaternion.AngleAxis(x, Vector3.right) * Quaternion.AngleAxis(y, Vector3.up);
        // 即 q = qz * qx * qy
        // 四元数乘法公式
        float qw = cosY * cosX * cosZ + sinY * sinX * sinZ;
        float qx = cosY * sinX * cosZ + sinY * cosX * sinZ;
        float qy = sinY * cosX * cosZ - cosY * sinX * sinZ;
        float qz = cosY * cosX * sinZ - sinY * sinX * cosZ;

        return new QuaternionImpl(qx, qy, qz, qw);
    }

    public static Quaternion lookRotation(Vector3 direction, Vector3 up){
        //TODO 下面实现有些问题， 现在先简单打个补丁就好
        direction = new Vector3Impl(-direction.getX(), direction.getY(), direction.getZ());

        // 归一化方向向量
        Vector3 forward = direction.normalized();
        Vector3 upNorm = up.normalized();

        // 计算右向量
        Vector3 right = upNorm.cross(forward).normalized();
        // 重新计算正上向量，确保正交
        Vector3 upOrtho = forward.cross(right);

        // 构建旋转矩阵
        // 列主序
        float m00 = right.getX();
        float m01 = right.getY();
        float m02 = right.getZ();

        float m10 = upOrtho.getX();
        float m11 = upOrtho.getY();
        float m12 = upOrtho.getZ();

        float m20 = forward.getX();
        float m21 = forward.getY();
        float m22 = forward.getZ();

        float trace = m00 + m11 + m22;
        float qw, qx, qy, qz;

        if (trace > 0) {
            float s = (float)Math.sqrt(trace + 1.0f) * 2f;
            qw = 0.25f * s;
            qx = (m21 - m12) / s;
            qy = (m02 - m20) / s;
            qz = (m10 - m01) / s;
        } else if ((m00 > m11) && (m00 > m22)) {
            float s = (float)Math.sqrt(1.0f + m00 - m11 - m22) * 2f;
            qw = (m21 - m12) / s;
            qx = 0.25f * s;
            qy = (m01 + m10) / s;
            qz = (m02 + m20) / s;
        } else if (m11 > m22) {
            float s = (float)Math.sqrt(1.0f + m11 - m00 - m22) * 2f;
            qw = (m02 - m20) / s;
            qx = (m01 + m10) / s;
            qy = 0.25f * s;
            qz = (m12 + m21) / s;
        } else {
            float s = (float)Math.sqrt(1.0f + m22 - m00 - m11) * 2f;
            qw = (m10 - m01) / s;
            qx = (m02 + m20) / s;
            qy = (m12 + m21) / s;
            qz = 0.25f * s;
        }

        return new QuaternionImpl(qx, qy, qz, qw);
    }

    public static Quaternion identity = new QuaternionImpl();

    /**
     * 旋转顺序是 zxy
     * @return
     */
    @Override
    public Vector3 getEulerAngle() {
        // 计算旋转矩阵的元素
        float xx = x * x;
        float yy = y * y;
        float zz = z * z;
        float ww = w * w;

        float m21 = 2.f * (y * z + w * x);

        // 处理万向节死锁情况
        if (Math.abs(m21) > 0.9999f) {
            float x = (float) Math.atan2(2.f * (this.x * z - w * y), 2.f * (w * this.x + y * z));
            float y = 0.f;
            float z = (float) (Math.PI * 0.5f);
            if (m21 < 0) z = -z;
            return new Vector3Impl(x, y, z);
        }

        // 正常情况下的欧拉角计算
        float vx = (float) Math.atan2(2.f * (w * x + y * z), ww - xx - yy + zz);
        float vy = (float) Math.asin(2.f * (w * y - z * x));
        float vz = (float) Math.atan2(2.f * (w * z + x * y), ww + xx - yy - zz);

        return new Vector3Impl(vx, vy, vz);
    }

    @Override
    public Quaternion mul(Quaternion other) {
        // 四元数乘法公式: q1 * q2 =
        // (w1*w2 - x1*x2 - y1*y2 - z1*z2,
        //  w1*x2 + x1*w2 + y1*z2 - z1*y2,
        //  w1*y2 - x1*z2 + y1*w2 + z1*x2,
        //  w1*z2 + x1*y2 - y1*x2 + z1*w2)

        float w1 = this.w;
        float x1 = this.x;
        float y1 = this.y;
        float z1 = this.z;

        float w2 = other.getW();
        float x2 = other.getX();
        float y2 = other.getY();
        float z2 = other.getZ();

        float newW = w1 * w2 - x1 * x2 - y1 * y2 - z1 * z2;
        float newX = w1 * x2 + x1 * w2 + y1 * z2 - z1 * y2;
        float newY = w1 * y2 - x1 * z2 + y1 * w2 + z1 * x2;
        float newZ = w1 * z2 + x1 * y2 - y1 * x2 + z1 * w2;

        return new QuaternionImpl(newX, newY, newZ, newW);
    }

    @Override
    public Quaternion conjugate() {
        // 四元数共轭：保持实部不变，虚部取反
        return new QuaternionImpl(-x, -y, -z, w);
    }

}
