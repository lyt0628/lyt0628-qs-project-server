package icu.lyt0628.qs.core.service;

import icu.lyt0628.qs.model.item.PropModel;
import reactor.core.publisher.Mono;

public interface PropService {
    Mono<PropModel> getPropModel(String propId);
}
