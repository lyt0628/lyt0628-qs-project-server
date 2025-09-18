package icu.lyt0628.qs.api.builder;

import icu.lyt0628.qs.api.dto.ChapterEventsReq;
import icu.lyt0628.qs.api.dto.ChapterEventsResp;
import icu.lyt0628.qs.proto.GameReq;
import icu.lyt0628.qs.proto.GameResp;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("prototype")
public class ChapterEventsSubscriptionBuilder
    extends AbstractSubscriptionBuilder<ChapterEventsReq, ChapterEventsResp> {

    @Override
    protected String doBuildPath(String parentPath) {
        return "";
    }

    @Override
    protected GameResp.Builder doBuildResp(GameResp.Builder builder, ChapterEventsResp domain) {
        return null;
    }

    @Override
    protected ChapterEventsReq extractReq(GameReq domain) {
        return null;
    }
}
