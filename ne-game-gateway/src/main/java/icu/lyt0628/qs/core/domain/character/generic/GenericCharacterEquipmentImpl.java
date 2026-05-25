package icu.lyt0628.qs.core.domain.character.generic;

import icu.lyt0628.qs.core.domain.item.Armor;
import icu.lyt0628.qs.core.domain.item.Weapon;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@Data
public class GenericCharacterEquipmentImpl
        implements GenericCharacterEquipment {
    private Weapon weapon;
    private Armor headArmor;
    private Armor bodyArmor;
    private Armor legArmor;
    private Armor footArmor;
}
