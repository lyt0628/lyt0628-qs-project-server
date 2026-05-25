package top.kzre.negame.abstraction.player;


import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import top.kzre.negame.abstraction.player.event.PlayerSessionEvent;

import java.util.Optional;

/**
 * 玩家的领域模型，请注意区别领域模型和模型实体
 * 因为有明显的数据的领域规则，所以必须使用 ECS 模式了
 */
public interface PlayerSession {

    Optional<Player> player();

    Optional<String> token();

    /**
     * DDD login
     */
    Mono<Void> login(Player player, String token);

    Mono<Void> logout();

    Mono<Void> logout(PlayerSessionEvent.LogoutReason reason);

    Flux<PlayerSessionEvent> sessionEvents();

}
