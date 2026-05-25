package icu.lyt0628.qs.core.domain.agent;

import icu.lyt0628.qs.core.domain.agent.actions.UnitAction;

import java.util.LinkedList;
import java.util.List;

public class GenericAgentBrainImpl implements GenericAgentBrain {
    private static final GenericAgentAction UNIT_ACTION = new UnitAction();
    private final List<GenericAgentAction> actions = new LinkedList<>();
    private GenericAgentAction activeAction = UNIT_ACTION;

    private float elapsedTime = 0f;

    @Override
    public void addAction(GenericAgentAction action) {
        if (action != null) {
            actions.add(action);
        }
    }

    @Override
    public void clearActions() {
        actions.clear();
    }

    @Override
    public GenericAgentAction[] getCandidates() {
        return new GenericAgentAction[0];
    }

    @Override
    public GenericAgentAction decide(GenericAgentContext context) {
        update(context);
        return activeAction;
    }

    private void update(GenericAgentContext context) {
        float deltaTime = context.deltaTime();

        // 行动生命周期结束，检查更新
        if (activeAction.getLifespan() < elapsedTime) {
            elapsedTime = 0f;
            if (!actions.isEmpty()) {
                activeAction = actions.removeFirst();
            } else {
                activeAction = UNIT_ACTION;
            }
        }

        elapsedTime += deltaTime; // 更新后再计时，确保动作至少执行一遍
    }
}
