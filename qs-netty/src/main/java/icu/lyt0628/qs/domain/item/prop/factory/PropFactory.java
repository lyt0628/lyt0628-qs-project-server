package icu.lyt0628.qs.domain.item.prop.factory;

import icu.lyt0628.qs.domain.item.Prop;
import reactor.core.publisher.Mono;

public interface PropFactory {
    Mono<Prop> getProp(PropFactoryContext context);
}
