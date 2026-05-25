package top.kzre.negame.world.system.move;

import lombok.extern.slf4j.Slf4j;
import top.kzre.neframework.engine.GameObject;
import top.kzre.neframework.engine.GameWorld;
import top.kzre.neframework.engine.KinematicCharacterController;
import top.kzre.negame.world.constant.EcsComponentKeys;
import top.kzre.negame.world.ecs.GameSystem;
import top.kzre.negame.world.ecs.WorldSystemManager;
import top.kzre.negame.world.entity.EntityManager;
import top.kzre.negame.world.entity.WorldAttributes;

import java.util.List;

@Slf4j
public class MoveSystem implements GameSystem {

    private boolean enabled = true;
    private WorldSystemManager manager;
    private EntityManager entityManager;

    @Override
    public void init(WorldSystemManager manager, GameWorld world) {
        this.manager = manager;
        this.entityManager = world.attr(WorldAttributes.ENTITY_MANAGER_KEY)
                .get().orElseThrow(() -> new IllegalStateException("EntityManager not set"));
    }

    @Override
    public void update(float deltaTime) {
        List<String> playerIds = manager.queryEcsEntities(EcsComponentKeys.PLAYER_MOVE_INTENT);
        if (playerIds.isEmpty()) return;

        for (String playerId : playerIds) {
            manager.getEcsComponent(playerId, EcsComponentKeys.PLAYER_MOVE_INTENT).ifPresent(input -> {
                GameObject go = entityManager.findByEntityId(playerId).orElse(null);
                if (go == null) return;

                // 优先使用物理控制器
                KinematicCharacterController controller =
                        go.getOrAddComponent(KinematicCharacterController.class,
                                KinematicCharacterController::new);
                if (controller != null) {
                    // 设置移动方向（输入已归一化）
                    if (input.getDirection() != null) {
                        if (input.isRun()) {
                            controller.setMoveDirection(input.getDirection()
                                    .scale(deltaTime * 5.7f));
                        } else {
                            controller.setMoveDirection(input.getDirection()
                                    .scale(deltaTime * 2.7f));
                        }

                    }

                    // 处理跳跃（仅当按下跳跃键且当前已在地面）
                    if (input.isJump() && controller.isGrounded()) {
                        controller.jump();
                    }

                }
            });
        }
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }

    @Override
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
}