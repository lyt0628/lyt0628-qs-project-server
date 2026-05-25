package top.kzre.negame.world.util;

import icu.lyt0628.physics.api.math.Quaternion;
import icu.lyt0628.physics.api.math.Vector3;
import jakarta.annotation.Nullable;

/**
 * 引擎数学类型与 Proto 消息的静态转换工具。
 */
public final class ProtoUtils {

    private ProtoUtils() {
    }

    public static top.kzre.negame.messages.model.common.v1.Vector3 convert(Vector3 v) {
        if (v == null) {
            return Physics.Vector3.ZERO;
        }
        return top.kzre.negame.messages.model.common.v1.Vector3.newBuilder()
                .setX(v.getX())
                .setY(v.getY())
                .setZ(v.getZ())
                .build();
    }

    public static top.kzre.negame.messages.model.common.v1.Quaternion convert(Quaternion q) {
        if (q == null) {
            return Physics.Quaternion.IDENTITY;
        }
        return top.kzre.negame.messages.model.common.v1.Quaternion.newBuilder()
                .setX(q.getX())
                .setY(q.getY())
                .setZ(q.getZ())
                .setW(q.getW())
                .build();
    }

    public static Vector3 convert(top.kzre.negame.messages.model.common.v1.Vector3 proto) {
        if (proto == null) {
            return Vector3.zero;
        }
        return new Vector3(proto.getX(), proto.getY(), proto.getZ());
    }

    public static @Nullable Vector3 convertNullable(top.kzre.negame.messages.model.common.v1.Vector3 proto) {
        if (proto == null) {
            return null;
        }
        return new Vector3(proto.getX(), proto.getY(), proto.getZ());
    }

    public static Quaternion convert(top.kzre.negame.messages.model.common.v1.Quaternion proto) {
        if (proto == null) {
            return Quaternion.identity;
        }
        return new Quaternion(proto.getX(), proto.getY(), proto.getZ(), proto.getW());
    }

    public static final class Physics {
        public static final class Vector3 {
            public static final top.kzre.negame.messages.model.common.v1.Vector3 ZERO =
                    top.kzre.negame.messages.model.common.v1.Vector3.newBuilder()
                            .setX(0)
                            .setY(0)
                            .setZ(0)
                            .build();
        }

        public static final class Quaternion {
            public static final top.kzre.negame.messages.model.common.v1.Quaternion IDENTITY =
                    top.kzre.negame.messages.model.common.v1.Quaternion.newBuilder()
                            .setX(0)
                            .setY(0)
                            .setZ(0)
                            .setW(1)
                            .build();
        }
    }
}