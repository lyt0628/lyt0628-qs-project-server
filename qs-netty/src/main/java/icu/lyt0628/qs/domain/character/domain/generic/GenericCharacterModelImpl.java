package icu.lyt0628.qs.domain.character.domain.generic;

import icu.lyt0628.qs.domain.character.domain.CharacterProfile;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * TODO 释放角色魔法(客户端魔法只是显示而已)
 */
@AllArgsConstructor
@Data
public class GenericCharacterModelImpl
    implements GenericCharacterModel{

    private GenericCharacterEquipment equipment;
    private GenericCharacterMagic magic;
    private CharacterProfile profile;

}
