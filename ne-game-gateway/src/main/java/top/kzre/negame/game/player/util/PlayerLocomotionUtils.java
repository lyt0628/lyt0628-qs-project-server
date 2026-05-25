package top.kzre.negame.game.player.util;

import icu.lyt0628.physics.api.math.Vector2;
import icu.lyt0628.physics.api.math.Vector2Interface;
import icu.lyt0628.physics.api.math.Vector3;
import top.kzre.neframework.core.Entity;

/**
 * 工具类：玩家移动和闪避。
 */
public final class PlayerLocomotionUtils {

    private PlayerLocomotionUtils() {
    }

    /**
     * 设置移动方向与奔跑状态。
     */
    public static void setMovement(Entity client, Vector3 direction, boolean isRun) {
        PlayerCharacterUtils.getCurrentCharacter(client).ifPresent(gc -> {
            Vector2Interface dir = new Vector2(direction.getX(), direction.getZ())
                    .scale(isRun ? 1f : 0.5f);
            gc.setMoveDirection(dir);
        });
    }

    /**
     * 停止移动。
     */
    public static void stopMovement(Entity client) {
        PlayerCharacterUtils.getCurrentCharacter(client)
                .ifPresent(gc -> gc.setMoveDirection(new Vector2(0f, 0f)));
    }

    /**
     * 执行闪避（方向可由调用者指定，若无方向则使用角色前方）。
     */
    public static void dodge(Entity client, Vector2Interface direction) {
        PlayerCharacterUtils.getCurrentCharacter(client)
                .ifPresent(gc -> gc.dodge(direction));
    }
}