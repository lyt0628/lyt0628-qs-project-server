package icu.lyt0628.qs.api.builder;

import icu.lyt0628.qs.api.dto.MoveReq;
import icu.lyt0628.qs.api.dto.MoveSync;
import icu.lyt0628.qs.api.util.DtoUtils;
import icu.lyt0628.qs.constant.MessagePaths;
import icu.lyt0628.qs.proto.GameReq;
import icu.lyt0628.qs.proto.GameResp;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("prototype")
public class MoveSyncSubscriptionBuilder extends AbstractSubscriptionBuilder<MoveReq, MoveSync> {


    private String entityId;

    public MoveSyncSubscriptionBuilder setEntityId(String entityId){
        this.entityId = entityId;
        return this;
    }

    @Override
    protected String doBuildPath(String parentPath) {
        return MessagePaths.MESSAGE_MOVE_SYNC_PREFIX + "." + entityId;
    }

    @Override
    protected MoveReq extractReq(GameReq domain) {
        // 请求只是为了提示客户端准备完成
        return new MoveReq();
    }

    @Override
    protected GameResp.Builder doBuildResp(GameResp.Builder builder, MoveSync domain) {
        builder.setMove(icu.lyt0628.qs.proto.msg.v1.MoveSync.newBuilder()
                        .setPosition(DtoUtils.convert(domain.position()))
                        .setRotation(DtoUtils.convert(domain.rotation()))
                .build());
        return builder;
    }
}
