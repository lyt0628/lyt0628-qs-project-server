package icu.lyt0628.qs.domain.agent;

import icu.lyt0628.qs.domain.GameEntity;

public record AgentContextImpl(float deltaTime,
                               GameEntity[] enemies)
        implements AgentContext {
}
