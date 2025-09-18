package icu.lyt0628.qs.system;

import icu.lyt0628.physics.api.math.Vector2;
import icu.lyt0628.qs.client.spawn.GameEntityManager;
import icu.lyt0628.qs.common.ecs.Entity;
import icu.lyt0628.qs.core.world.components.GameObject;
import icu.lyt0628.qs.domain.GameEntity;
import icu.lyt0628.qs.domain.character.domain.generic.GenericCharacterController;
import icu.lyt0628.qs.domain.character.domain.generic.GenericCharacterControllerHolder;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class GenericCharacterControllerSystemImpl implements GenericCharacterControllerSystem {

    /// 设置移动方向, 不包括移动速度
    public Mono<Void> setMoveDirection(Entity client, String entityId, Vector2 moveDir, boolean run) {
        return Mono.fromRunnable(()->{
            GameEntityManager entityMgr = client.getComponent(GameEntityManager.class);
            GameEntity entity = entityMgr.getGameEntity(entityId);

            // 来自客户端的动作，直接获取目标 而不是代理
            GameObject go = entity.getGameObject();
            GenericCharacterControllerHolder controllerHolder = go.getComponent(GenericCharacterControllerHolder.class);
            GenericCharacterController controller = controllerHolder.getController();
            controller.setMoveDirection(moveDir);
        }).then();
    }

    @Override
    public Mono<Void> dodge(Entity client, String entityId, Vector2 direction) {
        return Mono.fromRunnable(()->{
            GameEntityManager entityMgr = client.getComponent(GameEntityManager.class);
            GameEntity entity = entityMgr.getGameEntity(entityId);

            // 来自客户端的动作，直接获取目标 而不是代理
            GameObject go = entity.getGameObject();
            GenericCharacterControllerHolder controllerHolder = go.getComponent(GenericCharacterControllerHolder.class);
            GenericCharacterController controller = controllerHolder.getController();
            controller.dodge(direction);
        }).then();
    }
}
