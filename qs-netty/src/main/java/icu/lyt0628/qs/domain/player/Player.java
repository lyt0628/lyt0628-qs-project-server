package icu.lyt0628.qs.domain.player;

import icu.lyt0628.qs.domain.GameEntity;

/**
 * 玩家的领域模型，请注意区别领域模型和模型实体
 * 因为有明显的数据的领域规则，所以必须使用 ECS 模式了
 */
public interface Player {
    /**
     * 玩家id
     */
    String getPlayerId();

    /**
     * 玩家正在控制的角色
     */
    GameEntity getActiveCharacter();
}
