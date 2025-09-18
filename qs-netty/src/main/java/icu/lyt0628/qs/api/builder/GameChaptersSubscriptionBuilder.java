package icu.lyt0628.qs.api.builder;

import icu.lyt0628.qs.api.dto.GameChaptersResp;
import icu.lyt0628.qs.proto.GameReq;
import icu.lyt0628.qs.proto.GameResp;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("prototype")
public class GameChaptersSubscriptionBuilder
    extends AbstractSubscriptionBuilder<Object, GameChaptersResp> {
    @Override
    protected String doBuildPath(String parentPath) {
        return "";
    }

    @Override
    protected GameResp.Builder doBuildResp(GameResp.Builder builder, GameChaptersResp domain) {
        return null;
    }

    @Override
    protected Object extractReq(GameReq domain) {
        return null;
    }
}
