package icu.lyt0628.qs.domain.item.prop.factory;

import icu.lyt0628.qs.core.world.components.GameObject;
import icu.lyt0628.qs.domain.item.Prop;
import reactor.core.publisher.Mono;

public interface PropFactoryFacade {
    Mono<Prop> getProp(String propId, GameObject gameObject);
}
