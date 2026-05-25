package top.kzre.negame.world.world.player;

import icu.lyt0628.physics.api.math.Vector3;

import java.util.Optional;

public interface PlayerPositionHistoryManager {
    void recordPlayerPosition(String playerId, long timestamp, Vector3 position);

    Optional<Vector3> getPlayerPositionAt(String playerId, long targetTimestamp);

    void clearPlayerHistory(String playerId);
}