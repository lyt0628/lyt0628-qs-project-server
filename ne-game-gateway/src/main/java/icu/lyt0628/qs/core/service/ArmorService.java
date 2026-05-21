package icu.lyt0628.qs.core.service;

import icu.lyt0628.qs.core.model.ArmorInstance;
import reactor.core.publisher.Mono;

public interface ArmorService {
    Mono<ArmorInstance> getArmorInstance(String armorId);
}
