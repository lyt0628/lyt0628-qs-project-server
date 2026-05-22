package top.kzre.negame.world.world.aoi;

import icu.lyt0628.physics.api.math.Vector3;
import top.kzre.neframework.engine.GameObject;
import top.kzre.negame.world.entity.EntityManager;
import top.kzre.negame.world.world.PlayerManager;

import java.util.List;
import java.util.Map;

public interface AoiStrategy {
    void broadcast(PlayerManager playerManager,
                   List<GameObject> allEntities,
                   Map<String, Vector3> lastKnownPositions,
                   EntityManager entityManager);
}