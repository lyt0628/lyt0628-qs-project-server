package icu.lyt0628.qs.core.domain.agent;

import icu.lyt0628.qs.core.domain.GameEntity;

public record GenericAgentContextImpl(float deltaTime,
                                      GameEntity[] enemies)
        implements GenericAgentContext {
}
