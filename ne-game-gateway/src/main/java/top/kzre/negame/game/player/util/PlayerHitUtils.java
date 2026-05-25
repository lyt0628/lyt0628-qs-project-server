package top.kzre.negame.game.player.util;

import icu.lyt0628.physics.api.math.Vector2;
import icu.lyt0628.physics.api.math.Vector2Interface;
import lombok.extern.slf4j.Slf4j;
import top.kzre.neframework.core.Entity;

/**
 * 工具类：受击表现（播放硬直、击退等）。
 */
@Slf4j
public final class PlayerHitUtils {

    private PlayerHitUtils() {
    }

    public static void applyHit(Entity client, Vector2Interface direction, float speed, float impactTime, float stopTime) {
        PlayerCharacterUtils.getCurrentCharacter(client).ifPresentOrElse(
                gc -> {
                    Vector2Interface hitDir = direction != null ? direction : new Vector2(0f, 1f);
                    gc.hit(hitDir, speed, impactTime, stopTime);
                },
                () -> log.warn("执行受击表现失败：玩家实体 {} 未找到当前角色", client.getId())
        );
    }

    public static void applyHit(Entity client, float speed, float impactTime, float stopTime) {
        applyHit(client, null, speed, impactTime, stopTime);
    }
}