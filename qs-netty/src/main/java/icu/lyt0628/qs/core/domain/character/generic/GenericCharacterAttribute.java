package icu.lyt0628.qs.core.domain.character.generic;

public interface GenericCharacterAttribute {
    /**
     * 获取角色等级
     */
    int getLevel();

    /**
     * 获取角色经验值
     */
    int getExp();

    /**
     * 角色的移动速度，根据 talent 计算。与等级无关。
     * 直接影响 locoView 的移动速度。绑定工作由facade作为视图进行绑定
     */
    float getSpeed();
}