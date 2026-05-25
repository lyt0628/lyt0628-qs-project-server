package icu.lyt0628.qs.core.domain.agent.sensor;

import icu.lyt0628.qs.core.domain.GameEntity;

public class UnitSensor implements AgentSensor {
    @Override
    public GameEntity[] detect() {
        return new GameEntity[0];
    }
}
