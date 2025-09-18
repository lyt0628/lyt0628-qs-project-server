package icu.lyt0628.qs.domain.agent.sensor;

import icu.lyt0628.qs.domain.GameEntity;

public class UnitSensor implements AgentSensor{
    @Override
    public GameEntity[] detect() {
        return new GameEntity[0];
    }
}
