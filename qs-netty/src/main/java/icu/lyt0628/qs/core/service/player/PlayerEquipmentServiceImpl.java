package icu.lyt0628.qs.core.service.player;

import icu.lyt0628.qs.core.domain.character.generic.GenericCharacter;
import icu.lyt0628.qs.core.domain.character.generic.GenericCharacterEquipment;
import icu.lyt0628.qs.core.domain.character.generic.GenericCharacterModel;
import icu.lyt0628.qs.core.domain.item.Prop;
import icu.lyt0628.qs.core.domain.item.PropFactoryFacade;
import icu.lyt0628.qs.core.domain.item.Weapon;
import icu.lyt0628.qs.core.domain.item.WeaponFactoryFacade;
import icu.lyt0628.qs.core.service.GenericCharacterService;
import icu.lyt0628.qs.engine.GameObject;
import icu.lyt0628.qs.model.player.PlayerEquipment;
import icu.lyt0628.qs.repo.PlayerEquipmentRepo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import top.kzre.neframework.core.Entity;
import top.kzre.negame.game.player.component.PlayerEquipmentComponent;
import top.kzre.negame.abstraction.player.PlayerSession;
import top.kzre.negame.util.ClientEntityUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
public class PlayerEquipmentServiceImpl implements PlayerEquipmentService {

    @Override
    public Mono<PlayerEquipment> getPlayerEquipment(String playerId) {
        return Mono.empty();
    }



    @Override
    public Mono<Void> equipWeapon(Entity client, int slot, String weaponId) {
        return Mono.empty();
    }

    @Override
    public Mono<Void> switchWeapon(Entity client) {
        return Mono.empty();
    }

    @Override
    public Mono<Void> unequipWeapon(Entity client) {
        return Mono.empty();
    }

    @Override
    public Mono<Void> setWeaponSlot(Entity client, int slot, String weaponId) {
        return Mono.empty();
    }

    @Override
    public Mono<Void> useProp(Entity client, int slot) {
        return Mono.empty();
    }

    @Override
    public Mono<Void> setPropSlot(Entity client, int slot, String propId) {
        return Mono.empty();
    }
}