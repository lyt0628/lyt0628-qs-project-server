package icu.lyt0628.physics.api.math;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.With;

@Getter
@With
@AllArgsConstructor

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
     * 根据欧拉角（角度制，顺序 ZXY: Roll (Z), Pitch (X), Yaw (Y)）生成四元数。
     * @param pitch 绕 X 轴旋转角度（度）
     * @param yaw   绕 Y 轴旋转角度（度）
     * @param roll  绕 Z 轴旋转角度（度）
     */
    public static Quaternion euler(float pitch, float yaw, float roll) {
        // 转换为弧度
        float xRad = (float) Math.toRadians(pitch);
        float yRad = (float) Math.toRadians(yaw);
        float zRad = (float) Math.toRadians(roll);

        float halfX = xRad * 0.5f;
        float halfY = yRad * 0.5f;
        float halfZ = zRad * 0.5f;

        float sinX = (float) Math.sin(halfX);
        float cosX = (float) Math.cos(halfX);
        float sinY = (float) Math.sin(halfY);
        float cosY = (float) Math.cos(halfY);
        float sinZ = (float) Math.sin(halfZ);
        float cosZ = (float) Math.cos(halfZ);

        // q = qz * qx * qy
        float qw = cosY * cosX * cosZ + sinY * sinX * sinZ;
        float qx = cosY * sinX * cosZ + sinY * cosX * sinZ;
        float qy = sinY * cosX * cosZ - cosY * sinX * sinZ;
        float qz = cosY * cosX * sinZ - sinY * sinX * cosZ;

        return new QuaternionImpl(qx, qy, qz, qw).normalized();
    }

    /**
     * 获取欧拉角（角度制），顺序为 ZXY（Roll, Pitch, Yaw）
     * 返回的 Vector3 中 x = Pitch (绕 X 轴), y = Yaw (绕 Y 轴), z = Roll (绕 Z 轴)
     */
    @Override
    public Vector3 getEulerAngle() {
        float qx = x, qy = y, qz = z, qw = w;

        // 绕 Y 轴的正弦值 (sinYaw)
        float sinY = 2.0f * (qw * qy - qz * qx);
        final float epsilon = 1e-6f;
        float pitch, yaw, roll;

        if (Math.abs(sinY) >= 1.0f - epsilon) {
            // 万向锁，yaw 接近 ±90°
            yaw = (float) Math.asin(sinY);
            pitch = 2.0f * (float) Math.atan2(qx, qw);
            roll = 0.0f;
        } else {
            pitch = (float) Math.atan2(2.0f * (qw * qx + qy * qz), 1.0f - 2.0f * (qx * qx + qy * qy));
            yaw = (float) Math.asin(sinY);
            roll = (float) Math.atan2(2.0f * (qw * qz + qx * qy), 1.0f - 2.0f * (qy * qy + qz * qz));
        }

        // 弧度转角度
        float pitchDeg = (float) Math.toDegrees(pitch);
        float yawDeg   = (float) Math.toDegrees(yaw);
        float rollDeg  = (float) Math.toDegrees(roll);

        return new Vector3Impl(pitchDeg, yawDeg, rollDeg);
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

    @Override
    public Quaternion normalized() {
        float lenSq = x * x + y * y + z * z + w * w;
        if (lenSq == 0) {
            return this; // 避免除零，返回自身（旋转四元数不应为零，但安全处理）
        }
        float invLen = 1.0f / (float) Math.sqrt(lenSq);
        return new QuaternionImpl(x * invLen, y * invLen, z * invLen, w * invLen);
    }

    @Override
    public Vector3 rotate(Vector3 v) {
        // 四元数分量
        float qx = this.x;
        float qy = this.y;
        float qz = this.z;
        float qw = this.w;

        float vx = v.getX();
        float vy = v.getY();
        float vz = v.getZ();

        // t = 2 * cross(q.xyz, v)
        float tx = 2f * (qy * vz - qz * vy);
        float ty = 2f * (qz * vx - qx * vz);
        float tz = 2f * (qx * vy - qy * vx);

        // v' = v + qw * t + cross(q.xyz, t)
        float rx = vx + qw * tx + (qy * tz - qz * ty);
        float ry = vy + qw * ty + (qz * tx - qx * tz);
        float rz = vz + qw * tz + (qx * ty - qy * tx);

        return new Vector3Impl(rx, ry, rz);
    }

    @Override
    public String toString() {
        return getEulerAngle().toString();
    }
}
