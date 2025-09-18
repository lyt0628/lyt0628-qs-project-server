package icu.lyt0628.qs.domain.character.domain.generic.config.model;

import icu.lyt0628.qs.core.world.components.GameObject;
import icu.lyt0628.qs.domain.item.Weapon;
import reactor.core.publisher.Mono;

import java.util.function.Function;


public record GenericCharacterEquipmentData(Function<GameObject, Mono<Weapon>> weapon) {

}
