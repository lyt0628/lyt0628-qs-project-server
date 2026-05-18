package icu.lyt0628.qs.core.domain.item;

import icu.lyt0628.qs.engine.GameObject;
import reactor.core.publisher.Mono;

public interface PropFactoryFacade {
    Mono<Prop> getProp(String propId, GameObject gameObject);
}
