package icu.lyt0628.qs.core.domain.item;

import reactor.core.publisher.Mono;
import top.kzre.neframework.engine.GameObject;

public interface PropFactoryFacade {
    Mono<Prop> getProp(String propId, GameObject gameObject);
}
