package icu.lyt0628.qs.domain.item;

import icu.lyt0628.qs.model.item.ItemType;
import icu.lyt0628.qs.model.item.WeaponType;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

@ToString
@EqualsAndHashCode(callSuper = true)
@Getter
public abstract class WeaponBase extends ItemAdapter implements Weapon {
    private final WeaponType weaponType;

    public WeaponBase(String id, String classId, String description, WeaponType weaponType) {
        super(id, classId, description);
        this.weaponType = weaponType;
    }

    @Override
    public ItemType getItemType() {
        return ItemType.WEAPON;
    }
}
