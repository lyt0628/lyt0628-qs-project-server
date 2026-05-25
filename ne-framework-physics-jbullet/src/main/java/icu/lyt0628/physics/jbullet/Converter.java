package icu.lyt0628.physics.jbullet;

import com.bulletphysics.linearmath.Transform;
import icu.lyt0628.physics.api.math.Quaternion;
import icu.lyt0628.physics.api.math.Vector3;

import javax.vecmath.Quat4f;
import javax.vecmath.Vector3f;

public class Converter {
    public static Vector3f convert(Vector3 v) {
        return new Vector3f(v.getX(), v.getY(), v.getZ());
    }

    // Quaterion 有问题
    public static Quat4f convert(Quaternion q) {

        return new Quat4f(q.getX(), q.getY(), q.getZ(), q.getW());
    }

    public static Transform convert(icu.lyt0628.physics.api.Transform t) {

        var tr = new Transform();
        tr.setIdentity();
        tr.origin.set(convert(t.getPosition()));
        tr.setRotation(convert(t.getRotation()));
        return tr;
    }
}
