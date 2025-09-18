package icu.lyt0628.qs.domain.agent;

import icu.lyt0628.qs.domain.agent.actions.UnitAction;

import java.util.LinkedList;
import java.util.List;

public class AgentBrainImpl implements AgentBrain{
    private final List<AgentAction> actions = new LinkedList<>();
    private static final AgentAction UNIT_ACTION = new UnitAction();
    private AgentAction activeAction = UNIT_ACTION;

    private float elapsedTime = 0f;

    @Override
    public void addAction(AgentAction action) {
        if(action != null){
            actions.add(action);
        }
    }

    @Override
    public void clearActions() {
        actions.clear();
    }

    @Override
    public AgentAction[] getCandidates() {
        return new AgentAction[0];
    }

    @Override
    public AgentAction decide(AgentContext context) {
        update(context);
        return activeAction;
    }

    private void update(AgentContext context){
        float deltaTime = context.deltaTime();

        // 行动生命周期结束，检查更新
        if(activeAction.getLifespan() < elapsedTime){
            elapsedTime = 0f;
            if(!actions.isEmpty()){
                activeAction = actions.removeFirst();
            }else {
                activeAction = UNIT_ACTION;
            }
        }

        elapsedTime += deltaTime; // 更新后再计时，确保动作至少执行一遍
    }
}
