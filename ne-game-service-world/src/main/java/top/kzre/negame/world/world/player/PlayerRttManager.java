package top.kzre.negame.world.world.player;

import top.kzre.negame.world.model.PlayerRttInfo;

import java.util.Optional;

public interface PlayerRttManager {
    void updatePlayerRtt(String playerId, PlayerRttInfo newInfo);

    Optional<PlayerRttInfo> getPlayerRttInfo(String playerId);
}