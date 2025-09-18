package icu.lyt0628.qs.manage.service;

import icu.lyt0628.qs.model.entity.GenericCharacter;
import icu.lyt0628.qs.repo.GenericCharacterRepo;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public class GenericCharacterServiceImpl implements GenericCharacterService{
    private final GenericCharacterRepo genericCharacterRepo;

    public GenericCharacterServiceImpl(GenericCharacterRepo genericCharacterRepo) {
        this.genericCharacterRepo = genericCharacterRepo;
    }

    @Override
    public Mono<GenericCharacter> saveGenericCharacter(GenericCharacter character) {
        return genericCharacterRepo.save(character);
    }


}
