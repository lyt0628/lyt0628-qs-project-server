package icu.lyt0628.physics.api.collision.shape;

import lombok.AllArgsConstructor;
import lombok.Data;

@AllArgsConstructor
@Data
public class SphereModelImpl implements SphereModel {
    private float radius;

    @Override
    public ShapeType getType() {
        return ShapeType.SPHERE;
    }
}
