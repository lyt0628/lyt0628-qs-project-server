package top.kzre.negame.game.world;

import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;
import top.kzre.neframework.core.ContextEvent;
import top.kzre.negame.abstraction.world.RespawnWorldEventSource;
import top.kzre.negame.abstraction.world.event.RespawnWorldEvent;

import java.time.Duration;

@Component
public class RespawnWorldEventBus implements RespawnWorldEventSource {

    private final Sinks.Many<ContextEvent<RespawnWorldEvent>> eventSink =
            Sinks.many().multicast().directAllOrNothing();

    @Override
    public Flux<ContextEvent<RespawnWorldEvent>> respawnWorldEvents() {
        return eventSink.asFlux();
    }

    /**
     * 推送事件，失败时使用 busyLooping 自旋重试最多 2 秒。
     */
    public void push(ContextEvent<RespawnWorldEvent> contextEvent) {
        eventSink.emitNext(contextEvent,
                Sinks.EmitFailureHandler.busyLooping(Duration.ofSeconds(2)));
    }
}