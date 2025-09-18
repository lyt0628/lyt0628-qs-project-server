package icu.lyt0628.physics.api.collision.shape;

import icu.lyt0628.physics.api.math.Vector3;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class MeshModelImpl implements MeshModel {
    private List<Vector3> vertices;
    private List<Integer> indices;

    @Override
    public ShapeType getType() {
        return ShapeType.MESH;
    }
}
