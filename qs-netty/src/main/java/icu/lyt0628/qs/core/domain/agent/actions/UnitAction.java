package icu.lyt0628.qs.core.domain.agent.actions;

import icu.lyt0628.qs.core.domain.agent.GenericAgentAction;
import icu.lyt0628.qs.core.domain.agent.GenericAgentContext;

public class UnitAction implements GenericAgentAction {
    @Override
    public float getLifespan() {
        return 0;
    }

    @Override
    public void update(GenericAgentContext context) {

    }
}
