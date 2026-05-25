package icu.lyt0628.qs.core.domain.agent.actions;

import icu.lyt0628.physics.api.math.Vector2Interface;
import icu.lyt0628.qs.core.domain.agent.GenericAgentContext;
import icu.lyt0628.qs.core.domain.character.generic.GenericCharacter;

/// Ai控制行动，本质上还是命令模式
public class GenericCharacterMoveAction extends GenericAgentActionBase {
    private final GenericCharacter characterController;
    private Vector2Interface moveDir;


    public GenericCharacterMoveAction(GenericCharacter controller, Vector2Interface moveDir) {
        super(0f);
        this.characterController = controller;
        this.reset(moveDir);
    }

    @Override
    public void update(GenericAgentContext context) {
        characterController.setMoveDirection(moveDir);
    }

    // 初始化方法，用于池化
    public void reset(Vector2Interface moveDir) {
        this.moveDir = moveDir;

    }
}
