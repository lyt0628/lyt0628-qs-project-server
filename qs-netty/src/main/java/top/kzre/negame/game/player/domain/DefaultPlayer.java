package top.kzre.negame.game.player.domain;

import jakarta.annotation.Nullable;
import lombok.Getter;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.luaj.vm2.ast.Str;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;
import top.kzre.negame.abstraction.player.Player;

import java.util.Optional;

@Slf4j
public class DefaultPlayer implements Player {
    @Getter
    private final String playerId;

    private String avatarEntityId;
    private final Sinks.Many<Optional<String>> avatarSink = Sinks.many().replay().latest();

    public DefaultPlayer(@NonNull String playerId) {
        this.playerId = playerId;
    }

    public void setAvatar(@Nullable String avatarEntityId){
        this.avatarEntityId = avatarEntityId;
        avatarSink.emitNext(Optional.ofNullable(avatarEntityId), (signalType, emitResult) -> {
            if(emitResult.isFailure()){
                log.error("error when set player avatar entity id.");
            }
            return true;
        });
    }

    @Override
    public Flux<Optional<String>> avatarEntityId() {
        return avatarSink.asFlux();
    }

    @Override
    public Optional<String> currentAvatarEntityId() {
        return Optional.ofNullable(avatarEntityId);
    }
}
