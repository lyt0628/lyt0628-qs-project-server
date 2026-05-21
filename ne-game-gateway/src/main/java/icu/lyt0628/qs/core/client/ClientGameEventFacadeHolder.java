package icu.lyt0628.qs.core.client;

import icu.lyt0628.qs.api.event_ack.GameEventFacadeImpl;
import icu.lyt0628.qs.core.ComponentBase;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@RequiredArgsConstructor
@Deprecated
public class ClientGameEventFacadeHolder extends ComponentBase {
    private final GameEventFacadeImpl facade;
}
