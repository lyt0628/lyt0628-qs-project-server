package icu.lyt0628.qs.core.domain.agent.sensor;

import icu.lyt0628.qs.core.domain.GameEntity;

/**
 * 感知器，用于模拟AI的视觉和听觉主要是
 * 两中方式， 基于场景查询的方式和基于图烘焙的方式
 */
public interface AgentSensor {
    GameEntity[] detect();
}
