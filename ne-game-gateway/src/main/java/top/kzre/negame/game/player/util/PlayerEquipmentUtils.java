package top.kzre.negame.game.player.util;

import icu.lyt0628.qs.core.domain.item.Armor;
import icu.lyt0628.qs.core.domain.item.Weapon;
import lombok.extern.slf4j.Slf4j;
import top.kzre.neframework.core.Entity;

/**
 * 工具类：武器装备与卸装。
 */
@Slf4j
public final class PlayerEquipmentUtils {

    private PlayerEquipmentUtils() {
    }

    public static boolean equipWeapon(Entity client, Weapon weapon) {
        var result = PlayerCharacterUtils.getCurrentCharacter(client)
                .map(gc -> gc.equipWeapon(weapon))
                .orElse(false);
        if (!result) {
            log.warn("装备武器失败：玩家实体 {} 未找到当前角色", client.getId());
        }
        return result;
    }

    public static void equipWeaponForce(Entity client, Weapon weapon) {
        PlayerCharacterUtils.getCurrentCharacter(client).ifPresentOrElse(
                gc -> gc.equipWeaponForce(weapon),
                () -> log.warn("强制装备武器失败：玩家实体 {} 未找到当前角色", client.getId())
        );
    }

    public static boolean equipArmor(Entity client, Armor armor) {
        var result = PlayerCharacterUtils.getCurrentCharacter(client)
                .map(gc -> gc.equipArm(armor))
                .orElse(false);
        if (!result) {
            log.warn("装备防具失败：玩家实体 {} 未找到当前角色", client.getId());
        }
        return result;
    }
}