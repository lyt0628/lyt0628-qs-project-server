package top.kzre.negame.world.world.player;

import icu.lyt0628.physics.api.math.Vector3;
import top.kzre.negame.world.entity.EntityManager;

import java.util.Map;
import java.util.Optional;

public interface PlayerEntityManager {
    void updateEntityId(String playerId, String newEntityId);

    Optional<String> getPlayerEntityId(String playerId);

    Map<String, Vector3> getPlayerPositions(EntityManager entityManager);
}
