package icu.lyt0628.qs.core.service.player;

import icu.lyt0628.qs.model.player.PlayerCharacter;
import reactor.core.publisher.Mono;

/**
 * 玩家角色，创建，查询，总之就是存在性的服务
 */
public interface PlayerCharacterService {
    Mono<PlayerCharacter> getPlayerCharacter(String playerId, String characterId);

    Mono<PlayerCharacter> getOrCreatePlayerCharacter(String playerId, String characterId);

    Mono<PlayerCharacter> createPlayerCharacter(String playerId, String characterId);
}
