package icu.lyt0628.qs.domain.character.domain.generic;

import icu.lyt0628.qs.domain.item.Weapon;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@Data
public class GenericCharacterEquipmentImpl
    implements GenericCharacterEquipment{
    private Weapon weapon;
}
