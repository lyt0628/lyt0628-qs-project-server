package icu.lyt0628.physics.jbullet;

import com.bulletphysics.linearmath.QuaternionUtil;
import com.bulletphysics.linearmath.Transform;
import icu.lyt0628.physics.api.TransformImpl;
import icu.lyt0628.physics.api.math.Quaternion;
import icu.lyt0628.physics.api.math.Vector2;
import icu.lyt0628.physics.api.math.Vector2Interface;
import icu.lyt0628.physics.api.math.Vector3;

import javax.vecmath.Quat4f;
import javax.vecmath.Vector2f;
import javax.vecmath.Vector3f;

public class JBulletUtils {
    /**
     * 四元数到欧拉角度，顺序，和 Unity 保持一直
     *
     * @param q 四元数
     * @return q 对应的欧拉角
     */
    public static Vector3f Quant4fToEulerAngle(Quat4f q) {
        Vector3f eulerAngle = new Vector3f();
        // 偏航角，
        eulerAngle.y = (float) Math.asin(2 * (q.w * q.y - q.x * q.z));

        // 俯仰角，绕x
        eulerAngle.x = (float) Math.atan2(
                2 * (q.w * q.z + q.x * q.y),
                1 - 2 * (q.y * q.y + q.z * q.z)
        );

        // 翻滚角，绕z
        eulerAngle.z = (float) Math.atan2(
                2 * (q.w * q.x + q.y * q.z),
                1 - 2 * (q.x * q.x + q.y * q.y)
        );

        return eulerAngle;
    }

    public static Quat4f EulerAngle2Quant4f(float x, float y, float z) {
        Quat4f quaternion = new Quat4f();
        QuaternionUtil.setEuler(quaternion, x, y, z);

        return quaternion;
    }

    public static Vector3 convert(Vector3f v) {
        if (v == null) {
            return new Vector3();
        }
        return new Vector3(v.x, v.y, v.z);
    }

    public static Vector2Interface convert(Vector2f v) {
        if (v == null) {
            return new Vector2();
        }
        return new Vector2(v.x, v.y);
    }

    public static Quaternion convert(Quat4f q) {
        if (q == null) {
            return new Quaternion();
        }
        return new Quaternion(q.x, q.y, q.z, q.w);
    }

    public static Vector3f convert(Vector3 v) {
        if (v == null) {
            return new Vector3f();
        }
        return new Vector3f(v.getX(), v.getY(), v.getZ());
    }

    public static Vector2f convert(Vector2Interface v) {
        if (v == null) {
            return new Vector2f();
        }
        return new Vector2f(v.getX(), v.getY());
    }

    public static Quat4f convert(Quaternion q) {
        if (q == null) {
            return new Quat4f(0, 0, 0, 1);
        }
        return new Quat4f(q.getX(), q.getY(), q.getZ(), q.getW());
    }

    public static icu.lyt0628.physics.api.Transform convert(Transform t) {
        if (t == null) {
            return new TransformImpl();
        }
        //
        return new TransformImpl(convert(t.origin), convert(t.getRotation(new Quat4f())),
                Vector3.one);
    }

    public static Transform convert(icu.lyt0628.physics.api.Transform t) {
        if (t == null) {
            return new Transform();
        }
        Transform transform = new Transform();
        transform.origin.set(convert(t.getPosition()));
        transform.setRotation(convert(t.getRotation()));
        return transform;
    }
}
