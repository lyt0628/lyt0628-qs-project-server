package top.kzre.negame.game.player.service;

import icu.lyt0628.physics.api.math.Vector2Impl;
import icu.lyt0628.physics.api.math.Vector3Impl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import top.kzre.neframework.core.Entity;
import top.kzre.negame.game.player.util.PlayerLocomotionUtils;

/**
 * 玩家运动服务：提供命令式 + 响应式的移动与闪避操作。
 * 所有实际逻辑委托给 {@link PlayerLocomotionUtils} 工具类。
 */
@Slf4j
@Service
public class PlayerLocomotionService {

    /**
     * 处理移动意图，返回 Mono<Void> 表示操作已执行（或跳过）。
     */
    public Mono<Void> move(Entity client, Vector3Impl direction, boolean isRunning) {
        return Mono.fromRunnable(() ->
                PlayerLocomotionUtils.setMovement(client, direction, isRunning)
        );
    }

    /**
     * 停止移动。
     */
    public Mono<Void> stop(Entity client) {
        return Mono.fromRunnable(() ->
                PlayerLocomotionUtils.stopMovement(client)
        );
    }

    /**
     * 执行闪避，默认方向为角色前方（传入零向量）。
     */
    public Mono<Void> dodge(Entity client, Vector2Impl direction) {
        return Mono.fromRunnable(() ->
                PlayerLocomotionUtils.dodge(client, direction)
        );
    }
}