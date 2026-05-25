package icu.lyt0628.qs.core.domain.character.domain.talent;

/**
 * 天赋属性，用于玩家角色计算战斗属性。
 */
public interface Talent {
    int strength();

    int vitality();

    int intelligence();

    int dexterity();

    int spirit();

    int luck();
}