package icu.lyt0628.qs.api.builder;

import icu.lyt0628.qs.api.dto.LoadWorldProgressRespDto;
import icu.lyt0628.qs.constant.MessagePaths;
import icu.lyt0628.qs.proto.GameReq;
import icu.lyt0628.qs.proto.GameResp;
import icu.lyt0628.qs.proto.msg.v1.LoadWorldProgressResp;
import icu.lyt0628.qs.proto.msg.v1.LoadWorldState;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Scope("prototype")
@Component
public class LoadWorldMessageStreamBuilder
    extends AbstractSubscriptionBuilder<Object, LoadWorldProgressRespDto>
{
    @Override
    protected String doBuildPath(String parentPath) {
        return MessagePaths.LOAD_WORLD_PROGRESS;
    }

    @Override
    protected Object extractReq(GameReq domain) {

        return null;
    }

    @Override
    protected GameResp.Builder doBuildResp(GameResp.Builder builder, LoadWorldProgressRespDto domain) {
        builder.setLoadWorldProgressResp(LoadWorldProgressResp.newBuilder()
                        .setDescription(domain.message())
                        .setProgress(domain.progress())
                        .setState(convert(domain.state()))
                .build());
        return builder;
    }


    private static LoadWorldState convert(icu.lyt0628.qs.api.dto.LoadWorldState s){
        if(s == icu.lyt0628.qs.api.dto.LoadWorldState.SUCCESS){
            return LoadWorldState.LOAD_WORLD_STATE_LOADED;
        }else if(s == icu.lyt0628.qs.api.dto.LoadWorldState.FAULT){
            return LoadWorldState.LOAD_WORLD_STATE_FAILED;
        }else {
            return LoadWorldState.LOAD_WORLD_STATE_LOADING;
        }
    }
}
