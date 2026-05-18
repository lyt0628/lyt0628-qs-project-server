package icu.lyt0628.qs.core.domain.agent;

import icu.lyt0628.qs.core.domain.GameEntity;

public interface GenericAgentContext {
    /**
     * 获取感知到的敌对单位
     */
    GameEntity[] enemies();

    /**
     * 获取上次决策与本次决策的时间差
     */
    float deltaTime();
}
