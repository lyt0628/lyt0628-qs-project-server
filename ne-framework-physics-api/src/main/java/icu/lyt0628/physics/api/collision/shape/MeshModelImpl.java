package icu.lyt0628.physics.api.collision.shape;

import icu.lyt0628.physics.api.math.Vector3;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class MeshModelImpl implements MeshModel {
    private Vector3[] vertices;
    private int[] indices;

    @Override
    public ShapeType getType() {
        return ShapeType.MESH;
    }
}
