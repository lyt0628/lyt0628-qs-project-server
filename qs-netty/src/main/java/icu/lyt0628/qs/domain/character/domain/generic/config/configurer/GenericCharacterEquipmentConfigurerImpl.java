package icu.lyt0628.qs.domain.character.domain.generic.config.configurer;

import icu.lyt0628.hierarchyconfigurer.ParentBuilderConfigurerBase;
import icu.lyt0628.qs.core.world.components.GameObject;
import icu.lyt0628.qs.domain.character.domain.generic.config.model.GenericCharacterEquipmentData;
import icu.lyt0628.qs.domain.item.Weapon;
import reactor.core.publisher.Mono;

import java.util.function.Function;

public class GenericCharacterEquipmentConfigurerImpl
    extends ParentBuilderConfigurerBase<GenericCharacterEquipmentData,
        GenericCharacterEquipmentConfigurerImpl,
        GenericCharacterEquipmentConfigurer>
    implements GenericCharacterEquipmentConfigurer{

    private Function<GameObject, Mono<Weapon>> weapon;
    @Override
    public GenericCharacterEquipmentConfigurer weapon(Function<GameObject, Mono<Weapon>> weapon) {
        this.weapon = weapon;
        return this;
    }

    @Override
    protected GenericCharacterEquipmentData doBuild() {
        return new GenericCharacterEquipmentData(weapon);
    }
}
