package top.kzre.negame.game.player.util;

import icu.lyt0628.qs.core.client.spawn.EntityManager;
import icu.lyt0628.qs.core.domain.character.generic.GenericCharacter;
import lombok.extern.slf4j.Slf4j;
import top.kzre.neframework.core.Entity;
import top.kzre.negame.abstraction.player.PlayerSession;

import java.util.Optional;

/**
 * 工具类：从玩家实体中获取当前控制的角色组件。
 */
@Slf4j
public final class PlayerCharacterUtils {

    private PlayerCharacterUtils() {}

    public static Optional<GenericCharacter> getCurrentCharacter(Entity client) {
//        Optional<GenericCharacter> result = client.findComponent(PlayerSession.class)
//                .flatMap(session -> client.findComponent(EntityManager.class)
//                        .flatMap(em -> em.getEntity(session.getCharacterEntityId()))
//                        .flatMap(go -> go.findComponent(GenericCharacter.class)));
//        if (result.isEmpty()) {
//            log.debug("未找到玩家实体 {} 的当前角色 (GenericCharacter)", client.getId());
//        }

        return Optional.empty();
    }
}
