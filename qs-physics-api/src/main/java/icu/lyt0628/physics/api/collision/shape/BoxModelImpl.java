package icu.lyt0628.physics.api.collision.shape;

import icu.lyt0628.physics.api.math.Vector3;
import lombok.*;


@Data
@AllArgsConstructor
public class BoxModelImpl implements BoxModel {

    private Vector3 halfExtents;

    @Override
    public ShapeType getType() {
        return ShapeType.BOX;
    }
}
