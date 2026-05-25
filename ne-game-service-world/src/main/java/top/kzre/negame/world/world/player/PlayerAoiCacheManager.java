package top.kzre.negame.world.world.player;

import icu.lyt0628.physics.api.math.Vector3;

import java.util.Map;

public interface PlayerAoiCacheManager {
    Map<String, Vector3> getOrCreateKnownPositions(String playerId);

    void removeKnownPositions(String playerId);
}