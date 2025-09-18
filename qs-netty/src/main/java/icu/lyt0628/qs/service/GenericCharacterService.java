package icu.lyt0628.qs.service;

import icu.lyt0628.qs.model.entity.GenericCharacter;
import reactor.core.publisher.Mono;

public interface GenericCharacterService {
    Mono<GenericCharacter> getGenericCharacterByEntityRid(String entityId);

}
