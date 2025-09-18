package icu.lyt0628.qs.client.util;

import icu.lyt0628.qs.api.event_ack.GameEventFacade;
import icu.lyt0628.qs.common.ecs.ComponentBase;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@RequiredArgsConstructor
public class ClientGameEventFacadeHolder extends ComponentBase {
    private final GameEventFacade facade;
}
