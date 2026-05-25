package icu.lyt0628.physics.api.collision.shape;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Getter
public class CapsuleModelImpl implements CapsuleModel {
    private float radius;
    private float height;

    @Override
    public ShapeType getType() {
        return ShapeType.CAPSULE;
    }
}
