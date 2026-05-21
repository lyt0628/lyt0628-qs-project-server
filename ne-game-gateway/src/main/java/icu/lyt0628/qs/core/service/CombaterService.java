package icu.lyt0628.qs.core.service;

import icu.lyt0628.qs.model.combat.Combater;
import reactor.core.publisher.Mono;

@Deprecated
public interface CombaterService {
    Mono<Combater> getCombaterByEntityRid(String entityId);
}
