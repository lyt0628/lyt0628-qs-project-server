package icu.lyt0628.qs.manage.service;

import icu.lyt0628.qs.model.combat.Combater;
import reactor.core.publisher.Mono;

public interface CombaterService {
    Mono<Combater> saveCombater(Combater combater);
}
