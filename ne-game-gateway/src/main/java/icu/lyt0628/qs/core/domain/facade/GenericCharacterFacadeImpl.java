package icu.lyt0628.qs.core.domain.facade;

import icu.lyt0628.qs.core.domain.character.generic.GenericCharacter;
import icu.lyt0628.qs.core.domain.character.generic.GenericCharacterEquipment;
import icu.lyt0628.qs.core.domain.character.generic.GenericCharacterModel;
import icu.lyt0628.qs.core.domain.item.Armor;
import icu.lyt0628.qs.core.domain.item.Weapon;
import org.springframework.stereotype.Component;
import top.kzre.neframework.core.Entity;
import top.kzre.neframework.engine.GameObject;
import top.kzre.negame.world.spawn.EntityManager;

import java.util.Objects;

@Component
public class GenericCharacterFacadeImpl implements GenericCharacterFacade {
    @Override
    public boolean isEquipWeapon(Entity client, String entityId, String weaponId) {
        EntityManager entityManager = client.requireComponent(EntityManager.class);
        GameObject go = entityManager.getEntityx(entityId);
        if (go == null) {
            return false;
        }
        if (!go.containsComponent(GenericCharacter.class)) {
            return false;
        }

        GenericCharacter character = go.requireComponent(GenericCharacter.class);
        GenericCharacterModel model = character.getModel();
        GenericCharacterEquipment equipment = model.getEquipment();
        Weapon weapon = equipment.getWeapon();
        if (weapon == null) {
            return false;
        }
        return Objects.equals(weapon.getId(), weaponId);
    }

    @Override
    public Armor getArmor(Entity client, String entityId, String armorId) {
        return null;
    }

    @Override
    public Weapon getWeapon(Entity client, String entityId, String armorId) {
        return null;
    }
}
