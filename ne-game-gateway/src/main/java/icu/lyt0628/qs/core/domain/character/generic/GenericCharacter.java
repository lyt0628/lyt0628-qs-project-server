package icu.lyt0628.qs.core.domain.character.generic;

import icu.lyt0628.physics.api.math.Vector2Interface;
import icu.lyt0628.qs.core.domain.character.Character;
import icu.lyt0628.qs.core.domain.character.GameCharacter;
import icu.lyt0628.qs.core.domain.character.Leveling;
import icu.lyt0628.qs.core.domain.item.Armor;
import icu.lyt0628.qs.core.domain.item.Weapon;


public interface GenericCharacter extends Character, GameCharacter, Leveling {

    GenericCharacterModel getModel();

    /**
     * 装备武器
     *
     * @param weapon 被装备的武器
     * @return 武器是否装备成功
     */
    boolean equipWeapon(Weapon weapon);

    void equipWeaponForce(Weapon weapon);

    /**
     * 装备防具
     *
     * @param armor 被装备的防具
     * @return 防具是否装备成功
     */
    boolean equipArm(Armor armor);

    /**
     * @param direction 闪避方向和速度
     */
    void dodge(Vector2Interface direction);

    void lightAttack();

    void heavyAttack();
}