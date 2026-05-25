package top.kzre.negame.gateway.world.component;

import icu.lyt0628.qs.core.ComponentBase;
import lombok.Getter;
import lombok.Setter;
import reactor.core.Disposable;
import reactor.core.publisher.Flux;
import top.kzre.neframework.envelope.PushStream;
import top.kzre.negame.worldgrpc.proto.WorldEvent;

public class WorldHolder extends ComponentBase {
    @Getter
    @Setter
    private String worldId;
    @Getter
    @Setter
    private Flux<WorldEvent> worldEventStream;
    @Getter
    @Setter
    private Disposable worldEventSubscription;
    @Getter
    @Setter
    private PushStream worldPushStream;

    public boolean isInWorld() {
        return worldId != null && !worldId.isBlank();
    }
}