package icu.lyt0628.physics.api.util;

import icu.lyt0628.physics.api.math.Vector3;
import icu.lyt0628.physics.api.math.Vector3Impl;

/**
 * 非定义的计算，移动到 Utils 实现
 */
public class Vector3Utils {
    public static Vector3 lerp(Vector3 start, Vector3 end, float t){
        t = Math.clamp(t, 0, 1);
        float x = start.getX() + (end.getX() - start.getX()) * t;
        float y = start.getY() + (end.getY() - start.getY()) * t;
        float z = start.getZ() + (end.getZ() - start.getZ()) * t;
        return new Vector3Impl(x, y, z);
    }

    /**
     * 计算两个向量直接的角度，用角度值表示
     */
    public static float angle(Vector3 v1, Vector3 v2) {
        // 计算点积
        float dotProduct = v1.dot(v2);

        // 计算两个向量的模长
        float magnitude1 = v1.magnitude();
        float magnitude2 = v2.magnitude();

        // 处理零向量的情况
        if (magnitude1 == 0 || magnitude2 == 0) {
            return 0.0f;
        }

        // 计算夹角的余弦值，并确保其在有效范围内[-1, 1]
        float cosAngle = dotProduct / (magnitude1 * magnitude2);
        cosAngle = Math.max(-1.0f, Math.min(1.0f, cosAngle));

        // 计算夹角（弧度）并转换为角度
        return (float) (Math.acos(cosAngle) * 180.0 / Math.PI);
    }

    public static float distance(Vector3 v1, Vector3 v2) {
        var fx = (v1.getX() - v2.getX());
        var xc = fx * fx;
        var fy = (v1.getY() - v2.getY());
        var yc = fy * fy;
        var fz = (v1.getZ() - v2.getZ());
        var zc = fz * fz;

        return (float) Math.sqrt(xc + yc + zc);
    }

}
