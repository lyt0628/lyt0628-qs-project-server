package top.kzre.negame.world.spawn;

import icu.lyt0628.physics.api.math.Vector3;

import java.util.List;

public record SpawnContextImpl(List<Vector3> positions) implements SpawnContext {
    @Override
    public List<Vector3> getConcernPositions() {
        return positions;
    }
}
