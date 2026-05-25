package icu.lyt0628.qs.core.domain.character.generic;


import icu.lyt0628.qs.core.domain.magic.Magic;

/**
 * 角色装备的魔法
 */
public interface GenericCharacterMagic {
    Magic getMagic1();

    Magic getMagic(String magicId);
}
