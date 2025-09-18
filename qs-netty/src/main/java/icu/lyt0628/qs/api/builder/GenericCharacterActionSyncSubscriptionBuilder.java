package icu.lyt0628.qs.api.builder;

import icu.lyt0628.qs.api.dto.GenericCharacterActionReq;
import icu.lyt0628.qs.api.dto.GenericCharacterActionSync;
import icu.lyt0628.qs.api.dto.GenericCharacterControllerAction;
import icu.lyt0628.qs.api.util.DtoUtils;
import icu.lyt0628.qs.constant.MessagePaths;
import icu.lyt0628.qs.proto.GameReq;
import icu.lyt0628.qs.proto.GameResp;
import icu.lyt0628.qs.proto.model.character.v1.GenericCharacterViewAction;
import icu.lyt0628.qs.proto.model.character.v1.GenericCharacterViewSetDeadAction;
import icu.lyt0628.qs.proto.model.character.v1.MoveCommand;
import icu.lyt0628.qs.proto.msg.v1.GenericCharacterViewActionSync;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("prototype")
public class GenericCharacterActionSyncSubscriptionBuilder
extends AbstractSubscriptionBuilder<GenericCharacterActionReq, GenericCharacterActionSync>{

    private String entityId;

    public GenericCharacterActionSyncSubscriptionBuilder setEntityId(String entityId){
        this.entityId = entityId;
        return this;
    }

    @Override
    protected String doBuildPath(String parentPath) {
        return MessagePaths.MESSAGE_GENERIC_CHARACTER_ACTION_PREFIX + "." + entityId;
    }

    @Override
    protected GenericCharacterActionReq extractReq(GameReq domain) {
        return new GenericCharacterActionReq();
    }

    @Override
    protected GameResp.Builder doBuildResp(GameResp.Builder builder, GenericCharacterActionSync domain) {
        GenericCharacterControllerAction type = domain.getType();
        var msgType = convert(type);
        switch (type) {
            case SET_MOVE_DIRECTION -> {
                var data = domain.getMoveCommandData();
                builder.setGenericCharacterViewActionSync(icu.lyt0628.qs.proto.msg.v1.GenericCharacterViewActionSync.newBuilder()
                        .setType(msgType)
                        .setMoveCommand(MoveCommand.newBuilder()
                                .setMoveDir(DtoUtils.convert(data.moveDir()))
                                .setRun(data.run())
                                .build())
                        .build());
            }
            case SET_DEAD -> {
                boolean dead = domain.isDead();
                builder.setGenericCharacterViewActionSync(GenericCharacterViewActionSync.newBuilder()
                                .setType(msgType)
                                .setSetDeadAction(GenericCharacterViewSetDeadAction.newBuilder()
                                        .setIsDead(dead)
                                        .build())
                        .build());
            }
            case WEAPON_SKILL_A -> {
                // TODO 完成其他情况
            }
            case null, default -> {
            }
        }
        return builder;
    }

    private icu.lyt0628.qs.proto.model.character.v1.GenericCharacterViewAction convert(GenericCharacterControllerAction type){
        return switch (type) {
            case SET_MOVE_DIRECTION -> GenericCharacterViewAction.GENERIC_CHARACTER_VIEW_ACTION_SET_MOVE_DIRECTION;
            case WEAPON_SKILL_A -> GenericCharacterViewAction.GENERIC_CHARACTER_VIEW_ACTION_USE_WEAPON_SKILL_A;
            case SET_DEAD -> GenericCharacterViewAction.GENERIC_CHARACTER_VIEW_ACTION_SET_DEAD;
            case null, default -> GenericCharacterViewAction.GENERIC_CHARACTER_VIEW_ACTION_UNKNOWN;
        };
    }
}
