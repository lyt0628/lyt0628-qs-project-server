package icu.lyt0628.qs.domain.agent.actions;

import icu.lyt0628.physics.api.math.Vector2;
import icu.lyt0628.qs.domain.agent.AgentContext;
import icu.lyt0628.qs.domain.character.domain.generic.GenericCharacterController;

/// Ai控制行动，本质上还是命令模式
public class MoveAction extends AgentActionBase {
    private final GenericCharacterController characterView;
    private Vector2 moveDir;
    private boolean run;

    public MoveAction(float lifespan, GenericCharacterController characterView, Vector2 moveDir, boolean run) {
        super(lifespan);
        this.characterView = characterView;
        this.reset(moveDir, run);
    }

    @Override
    public void update(AgentContext context) {
        characterView.setMoveDirection(moveDir);
    }

    // 初始化方法，用于池化
    public void reset(Vector2 moveDir, boolean run){
        this.moveDir = moveDir;
        this.run = run;
    }
}
