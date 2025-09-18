package icu.lyt0628.qs.util;

import icu.lyt0628.physics.api.math.Quaternion;
import icu.lyt0628.physics.api.math.QuaternionImpl;
import icu.lyt0628.physics.api.math.Vector3;
import icu.lyt0628.physics.api.math.Vector3Impl;

public class ModelUtils {

    public static icu.lyt0628.qs.model.math.Vector3 convert(Vector3 v){
        if(v == null) {
            throw new IllegalArgumentException();
        }

        return new icu.lyt0628.qs.model.math.Vector3(v.getX(), v.getY(), v.getZ());
    }

    public static icu.lyt0628.qs.model.math.Quaternion convert(Quaternion q){
        if(q == null){
            throw new IllegalArgumentException();
        }

        return new icu.lyt0628.qs.model.math.Quaternion(q.getX(), q.getY(), q.getZ(), q.getW());
    }

    public static Vector3 convert(icu.lyt0628.qs.model.math.Vector3 v){
        if(v == null){
            return Vector3Impl.zero;
        }
        return new Vector3Impl(v.getX(), v.getY(), v.getZ());
    }
    public static Quaternion convert(icu.lyt0628.qs.model.math.Quaternion q){
        if(q == null){
            return QuaternionImpl.identity;
        }
        return new QuaternionImpl(q.getX(), q.getY(), q.getZ(), q.getW());
    }
}
