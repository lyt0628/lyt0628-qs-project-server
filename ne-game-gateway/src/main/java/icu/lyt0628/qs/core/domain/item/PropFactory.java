package icu.lyt0628.qs.core.domain.item;

import reactor.core.publisher.Mono;

public interface PropFactory {
    Mono<Prop> getProp(PropFactoryContext context);
}
