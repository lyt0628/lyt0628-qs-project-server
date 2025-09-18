package icu.lyt0628.qs.client.player;

import icu.lyt0628.qs.core.world.components.GameObject;

/**
 * 管理玩家控制的角色
 */
public interface PlayerCharacterHolder {
    /**
     * 因为 Character没有一个明确的核心组件，所以
     * 直接传递 GameObject 比较合适
     */
    GameObject getCharacter();
}
