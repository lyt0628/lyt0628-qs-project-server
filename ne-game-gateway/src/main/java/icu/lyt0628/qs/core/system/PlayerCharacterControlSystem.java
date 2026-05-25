package icu.lyt0628.qs.core.system;

import icu.lyt0628.physics.api.math.Vector2Interface;
import reactor.core.publisher.Mono;
import top.kzre.neframework.core.Entity;

/**
 * 玩家角色控制指令的处理程序
 */
public interface PlayerCharacterControlSystem {
    Mono<Void> setMoveDirection(Entity client, String entityId, Vector2Interface moveDir, boolean run);

    Mono<Void> dodge(Entity client, String entityId, Vector2Interface direction);
}