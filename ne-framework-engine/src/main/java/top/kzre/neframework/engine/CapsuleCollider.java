package top.kzre.neframework.engine;

import icu.lyt0628.physics.api.collision.shape.CapsuleModelImpl;
import icu.lyt0628.physics.api.collision.shape.CollisionShapeModel;
import icu.lyt0628.physics.api.math.Vector3;
import lombok.Getter;
import lombok.Setter;


@Setter
@Getter

public class CapsuleCollider extends Collider {
    private float radius;
    private float height;
    private Vector3 center; // 中心点偏移

    @Override
    protected CollisionShapeModel getShape() {
        return new CapsuleModelImpl(radius, height);
    }
}
