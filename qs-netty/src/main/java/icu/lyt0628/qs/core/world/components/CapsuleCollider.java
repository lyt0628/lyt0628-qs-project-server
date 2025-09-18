package icu.lyt0628.qs.core.world.components;

import icu.lyt0628.physics.api.collision.shape.CapsuleModelImpl;
import icu.lyt0628.physics.api.collision.shape.CollisionShapeModel;
import icu.lyt0628.physics.api.math.Vector3;
import lombok.Getter;
import lombok.Setter;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Setter
@Getter
@Component
@Scope("prototype")
public class CapsuleCollider extends Collider{
    private float radius;
    private float height;
    private Vector3 center; // 中心点偏移

    @Override
    protected CollisionShapeModel getShape() {
        return new CapsuleModelImpl(radius, height);
    }
}
