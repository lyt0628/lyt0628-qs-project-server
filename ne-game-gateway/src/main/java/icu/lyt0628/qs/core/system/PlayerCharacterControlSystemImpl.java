package icu.lyt0628.qs.core.system;

import icu.lyt0628.physics.api.math.Vector2Interface;
import icu.lyt0628.qs.core.domain.character.generic.GenericCharacter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import top.kzre.neframework.core.Entity;
import top.kzre.negame.world.spawn.EntityManager;

@Slf4j
@Service
public class PlayerCharacterControlSystemImpl implements PlayerCharacterControlSystem {
    /// 设置移动方向, 不包括移动速度
    public Mono<Void> setMoveDirection(Entity client, String entityId, Vector2Interface moveDir, boolean run) {
        return Mono.fromRunnable(() -> {
            EntityManager entityMgr = client.requireComponent(EntityManager.class);
            entityMgr.getEntity(entityId)
                    .ifPresentOrElse(gameObject -> {
                        GenericCharacter controller = gameObject.requireComponent(GenericCharacter.class);
                        controller.setMoveDirection(moveDir);
                    }, () -> log.warn(""));
        });
    }

    @Override
    public Mono<Void> dodge(Entity client, String entityId, Vector2Interface direction) {
        return Mono.fromRunnable(() -> {
            EntityManager entityMgr = client.requireComponent(EntityManager.class);
            entityMgr.getEntity(entityId)
                    .ifPresentOrElse(gameObject -> {
                        gameObject.findComponent(GenericCharacter.class)
                                .ifPresentOrElse(controller -> {
                                    controller.dodge(direction);
                                }, () -> log.warn(""));
                    }, () -> log.warn(""));
        });
    }
}
