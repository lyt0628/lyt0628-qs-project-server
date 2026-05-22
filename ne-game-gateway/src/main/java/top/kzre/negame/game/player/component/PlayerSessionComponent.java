package top.kzre.negame.game.player.component;

import icu.lyt0628.qs.core.ComponentBase;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Sinks;
import top.kzre.negame.abstraction.player.Player;
import top.kzre.negame.abstraction.player.PlayerSession;
import top.kzre.negame.abstraction.player.event.PlayerSessionEvent;

import java.util.Objects;
import java.util.Optional;

@Slf4j
public class PlayerSessionComponent extends ComponentBase implements PlayerSession {

    // 当前登录的玩家（null 表示未登录）
    private volatile Player curPlayer = null;
    // 当前会话的 token（JWT 等）
    private volatile String curToken = null;

    private final Sinks.Many<PlayerSessionEvent> eventSink = Sinks.many().replay().latest();

    @Override
    public Optional<Player> player() {
        return Optional.ofNullable(curPlayer);
    }

    @Override
    public Optional<String> token() {
        return Optional.ofNullable(curToken);
    }

    @Override
    public Mono<Void> login(Player player, String token) {
        if (player == null) {
            return Mono.error(new IllegalArgumentException("Player cannot be null"));
        }
        return Mono.fromRunnable(() -> {
            Player current = curPlayer;
            if (current != null && Objects.equals(current.getPlayerId(), player.getPlayerId())) {
                // 同一玩家重复登录，仅更新 token
                curToken = token;
                log.warn("Player {} already logged in, token updated", player.getPlayerId());
                return;
            }
            curPlayer = player;
            curToken = token;
            eventSink.emitNext(PlayerSessionEvent.login(player), (signalType, emitResult) -> {
                if (emitResult.isFailure()) {
                    log.error("Failed to emit login event: {}", emitResult);
                }
                return true;
            });
        });
    }

    @Override
    public Mono<Void> logout() {
        return logout(PlayerSessionEvent.LogoutReason.LOGOUT);
    }

    @Override
    public Mono<Void> logout(PlayerSessionEvent.LogoutReason reason) {
        return Mono.fromRunnable(() -> {
            Player player = curPlayer;
            if (player == null) {
                log.warn("Logout called but no player is logged in");
                return;
            }
            curPlayer = null;
            curToken = null;  // 清除 token
            eventSink.emitNext(PlayerSessionEvent.logout(player, reason), (signalType, emitResult) -> {
                if (emitResult.isFailure()) {
                    log.error("Failed to emit logout event: {}", emitResult);
                }
                return true;
            });
        });
    }

    @Override
    public Flux<PlayerSessionEvent> sessionEvents() {
        return eventSink.asFlux();
    }
}