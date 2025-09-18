package icu.lyt0628.qs.service;

import icu.lyt0628.qs.model.combat.Combater;
import reactor.core.publisher.Mono;

public interface CombaterService {
    Mono<Combater> getCombaterByEntityRid(String entityId);
}
