package icu.lyt0628.qs.domain.agent.actions;

import icu.lyt0628.qs.domain.agent.AgentAction;
import lombok.Getter;


@Getter
public abstract class AgentActionBase implements AgentAction {
    private final float lifespan;

    public AgentActionBase(float lifespan) {
        this.lifespan = lifespan;
    }
}
