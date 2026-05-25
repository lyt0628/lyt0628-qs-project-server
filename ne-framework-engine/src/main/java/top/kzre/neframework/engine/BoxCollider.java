package top.kzre.neframework.engine;

import icu.lyt0628.physics.api.collision.shape.CollisionShapeModel;
import icu.lyt0628.physics.api.math.Vector3;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Data
public class BoxCollider extends Collider {
    private Vector3 halfExtents;

    @Override
    protected CollisionShapeModel getShape() {
        return null;
    }
}
