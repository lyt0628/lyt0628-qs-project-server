package top.kzre.negame.gateway.util;


import reactor.core.scheduler.Schedulers;

public final class ProtoUtils {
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

    public static top.kzre.negame.messages.model.common.v1.Vector3 convert(icu.lyt0628.physics.api.math.Vector3 v) {
        if (v == null) {
            return Physics.Vector3.ZERO;
        }
        return top.kzre.negame.messages.model.common.v1.Vector3.newBuilder()
                .setX(v.getX())
                .setY(v.getY())
                .setZ(v.getZ())
                .build();
    }

    public static top.kzre.negame.messages.model.common.v1.Quaternion convert(icu.lyt0628.physics.api.math.Quaternion q) {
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


}