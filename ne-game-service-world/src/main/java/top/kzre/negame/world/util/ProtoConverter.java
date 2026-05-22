package top.kzre.negame.world.util;

import icu.lyt0628.physics.api.math.Quaternion;
import icu.lyt0628.physics.api.math.Vector3;

/**
 * 引擎数学类型与 Proto 消息的静态转换工具。
 */
public final class ProtoConverter {

    private ProtoConverter() {}

    public static top.kzre.negame.messages.model.common.v1.Physics.Vector3 toProto(Vector3 v) {
        return top.kzre.negame.messages.model.common.v1.Physics.Vector3.newBuilder()
                .setX(v.getX())
                .setY(v.getY())
                .setZ(v.getZ())
                .build();
    }

    public static top.kzre.negame.messages.model.common.v1.Physics.Quaternion toProto(Quaternion q) {
        return top.kzre.negame.messages.model.common.v1.Physics.Quaternion.newBuilder()
                .setX(q.getX())
                .setY(q.getY())
                .setZ(q.getZ())
                .setW(q.getW())
                .build();
    }
}