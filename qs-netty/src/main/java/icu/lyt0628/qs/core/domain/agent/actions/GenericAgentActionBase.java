package icu.lyt0628.qs.core.domain.agent.actions;

import icu.lyt0628.qs.core.domain.agent.GenericAgentAction;
import lombok.Getter;


@Getter
public abstract class GenericAgentActionBase implements GenericAgentAction {
    private final float lifespan;

    public GenericAgentActionBase(float lifespan) {
        this.lifespan = lifespan;
    }
}
