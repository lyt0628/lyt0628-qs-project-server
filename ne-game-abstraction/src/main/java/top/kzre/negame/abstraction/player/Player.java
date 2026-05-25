package top.kzre.negame.abstraction.player;

import reactor.core.publisher.Flux;

import java.util.Optional;

public interface Player {
    String getPlayerId();

    /**
     * 当前控制角色的实体id
     */
    Flux<Optional<String>> avatarEntityId();

    Optional<String> currentAvatarEntityId();
}
