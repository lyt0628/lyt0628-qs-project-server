package top.kzre.negame.game.player.util;

import icu.lyt0628.qs.core.domain.character.generic.GenericCharacter;
import lombok.extern.slf4j.Slf4j;
import top.kzre.neframework.core.Entity;

/**
 * 工具类：玩家武器技能动作（轻攻击、重攻击）。
 */
@Slf4j
public final class PlayerWeaponSkillUtils {

    private PlayerWeaponSkillUtils() {
    }

    public static void lightAttack(Entity client) {
        PlayerCharacterUtils.getCurrentCharacter(client).ifPresentOrElse(
                GenericCharacter::lightAttack,
                () -> log.warn("轻攻击失败：玩家实体 {} 未找到当前角色", client.getId())
        );
    }

    public static void heavyAttack(Entity client) {
        PlayerCharacterUtils.getCurrentCharacter(client).ifPresentOrElse(
                GenericCharacter::heavyAttack,
                () -> log.warn("重攻击失败：玩家实体 {} 未找到当前角色", client.getId())
        );
    }
}
