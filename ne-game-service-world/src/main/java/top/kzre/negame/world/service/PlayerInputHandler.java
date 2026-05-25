package top.kzre.negame.world.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import top.kzre.negame.world.constant.EcsComponentKeys;
import top.kzre.negame.world.ecs.WorldSystemManager;
import top.kzre.negame.world.model.PlayerMoveIntent;
import top.kzre.negame.world.system.move.MoveIntentComponent;
import top.kzre.negame.world.util.EcsUtils;
import top.kzre.negame.world.world.GlobalPlayerManager;
import top.kzre.negame.world.world.WorldInstance;
import top.kzre.negame.world.world.WorldManager;

import java.util.Optional;

@Slf4j
@Service
public class PlayerInputHandler {
    private final GlobalPlayerManager playerManager;
    private final WorldManager worldManager;

    public PlayerInputHandler(GlobalPlayerManager playerManager, WorldManager worldManager) {
        this.playerManager = playerManager;
        this.worldManager = worldManager;
    }

    public void playerMove(String playerId, PlayerMoveIntent intent) {
        if (!playerManager.existsPlayer(playerId)) {
            log.warn("invalid player");
            return;
        }
        Optional<String> playerWorldId = playerManager.getPlayerWorldId(playerId);
        if (playerWorldId.isEmpty()) {
            log.warn("player does not enter world.");
            return;
        }
        String worldId = playerWorldId.get();
        WorldInstance world = worldManager.getWorld(worldId);
        Optional<String> playerEntityId = world.getPlayerManager().getPlayerEntityId(playerId);
        if (playerEntityId.isEmpty()) {
            log.warn("player has no valid avatarOpt.");
            return;
        }
        String avatarId = playerEntityId.get();

        WorldSystemManager systemManager = world.getSystemManager();
        var moveIntent = EcsUtils.getOrAddComponent(systemManager, avatarId,
                EcsComponentKeys.PLAYER_MOVE_INTENT, MoveIntentComponent::new);

        moveIntent.update(intent.getDirection(), intent.isJump(), intent.isRun());
    }
}
