package icu.lyt0628.physics.api.util;

import icu.lyt0628.physics.api.math.Quaternion;
import icu.lyt0628.physics.api.math.QuaternionImpl;

public class QuaternionUtils {
    public static Quaternion lerp(Quaternion start, Quaternion end, float t){
        t = Math.clamp(t, 0, 1);
        float x = start.getX() + (end.getX() - start.getX()) * t;
        float y = start.getY() + (end.getY() - start.getY()) * t;
        float z = start.getZ() + (end.getZ() - start.getZ()) * t;
        float w = start.getW() + (end.getW() - start.getW()) * t;
        return new QuaternionImpl(x, y, z, w);
    }

    public static Quaternion slerp(Quaternion start, Quaternion end, float t) {
        // 计算两个四元数的点积（cosθ）
        float dot = start.getX() * end.getX() +
                start.getY() * end.getY() +
                start.getZ() * end.getZ() +
                start.getW() * end.getW();

        // 处理四元数的双倍覆盖特性：如果点积为负，反转其中一个四元数以获取最短路径
        float sign = 1.0f;
        if (dot < 0) {
            dot = -dot;  // 反转点积符号
            sign = -1.0f; // 标记需要反转end四元数
        }

        // 定义插值结果变量
        float x, y, z, w;

        // 检查点积是否接近1（避免除零错误）
        if (dot > 0.9995f) {
            // 近似线性插值（当角度非常小时）
            x = start.getX() + t * (sign * end.getX() - start.getX());
            y = start.getY() + t * (sign * end.getY() - start.getY());
            z = start.getZ() + t * (sign * end.getZ() - start.getZ());
            w = start.getW() + t * (sign * end.getW() - start.getW());
        } else {
            // 计算实际角度θ (arccos结果在[0, π]之间)
            float theta = (float) Math.acos(Math.min(1.0f, Math.max(-1.0f, dot))); // 确保dot在有效范围内
            float sinTheta = (float) Math.sin(theta);

            // 计算插值系数
            float coeff1 = (float) Math.sin((1 - t) * theta) / sinTheta;
            float coeff2 = (float) Math.sin(t * theta) / sinTheta * sign;

            // 应用系数进行球面插值
            x = coeff1 * start.getX() + coeff2 * end.getX();
            y = coeff1 * start.getY() + coeff2 * end.getY();
            z = coeff1 * start.getZ() + coeff2 * end.getZ();
            w = coeff1 * start.getW() + coeff2 * end.getW();
        }

        // 归一化插值结果（防止浮点误差累积）
        float norm = (float) Math.sqrt(x * x + y * y + z * z + w * w);
        if (norm > 0) { // 避免除零
            x /= norm;
            y /= norm;
            z /= norm;
            w /= norm;
        }

        // 返回新四元数（假设存在Vector3Impl类似的实现类）
        return new QuaternionImpl(x, y, z, w);
    }
}
