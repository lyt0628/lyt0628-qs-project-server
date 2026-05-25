package icu.lyt0628.qs.core.service;

import icu.lyt0628.qs.core.domain.item.Weapon;
import icu.lyt0628.qs.model.entity.GenericCharacter;
import icu.lyt0628.qs.repo.GenericCharacterRepo;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import top.kzre.neframework.engine.GameObject;

@Service
public class GenericCharacterServiceImpl implements GenericCharacterService {
    private final GenericCharacterRepo genericCharacterRepo;

    public GenericCharacterServiceImpl(GenericCharacterRepo genericCharacterRepo) {
        this.genericCharacterRepo = genericCharacterRepo;
    }

    @Override
    public Mono<GenericCharacter> getGenericCharacterByEntityRid(String entityRid) {
        return genericCharacterRepo.findByEntityRid(entityRid)
                .switchIfEmpty(Mono.error(new Exception()));
    }

    @Override
    public boolean isGenericCharacter(GameObject go) {
        return go.containsComponent(icu.lyt0628.qs.core.domain.character.generic.GenericCharacter.class);
    }

    @Override
    public Weapon getWeapon(GameObject go) {
        if (!isGenericCharacter(go)) {
            return null;
        }
        icu.lyt0628.qs.core.domain.character.generic.GenericCharacter character = go.requireComponent(icu.lyt0628.qs.core.domain.character.generic.GenericCharacter.class);
        return character.getModel().getEquipment().getWeapon();
    }
}
