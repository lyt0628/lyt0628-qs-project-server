package icu.lyt0628.qs.domain.agent.actions;

import icu.lyt0628.qs.domain.agent.AgentAction;
import icu.lyt0628.qs.domain.agent.AgentContext;

public class UnitAction implements AgentAction {
    @Override
    public float getLifespan() {
        return 0;
    }

    @Override
    public void update(AgentContext context) {

    }
}
