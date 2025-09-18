package icu.lyt0628.qs.manage.service;

import icu.lyt0628.qs.model.entity.GenericCharacter;
import reactor.core.publisher.Mono;

public interface GenericCharacterService {
    Mono<GenericCharacter> saveGenericCharacter(GenericCharacter character);
//    Mono<GenericCharacter> saveGenericCharacterByEntityId(GenericCharacter character);
}
