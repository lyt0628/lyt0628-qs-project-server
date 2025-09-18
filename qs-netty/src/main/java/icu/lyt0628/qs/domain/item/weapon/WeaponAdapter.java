package icu.lyt0628.qs.domain.item.weapon;

import icu.lyt0628.qs.domain.item.Weapon;
import icu.lyt0628.qs.model.item.ItemType;
import icu.lyt0628.qs.model.item.WeaponType;
import lombok.Getter;

public abstract class WeaponAdapter implements Weapon {
    @Getter
    private final String id;
    private final WeaponModel model;

    public WeaponAdapter(String id, WeaponModel model) {
        this.id = id;
        this.model = model;
    }

    @Override
    public WeaponType getWeaponType() {
        return model.type();
    }


    @Override
    public String getClassId() {
        return model.classId();
    }



    @Override
    public ItemType getItemType() {
        return ItemType.WEAPON;
    }


    @Override
    public void lightAttack(WeaponSkillContext context) {

    }

    @Override
    public void equip() {

    }

    @Override
    public void unequip() {

    }

    @Override
    public void dispose() {

    }
}
