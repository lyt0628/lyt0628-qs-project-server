package icu.lyt0628.qs.api.builder;

import icu.lyt0628.qs.api.dto.DialogReqDto;
import icu.lyt0628.qs.api.dto.DialogRespDto;
import icu.lyt0628.qs.proto.GameReq;
import icu.lyt0628.qs.proto.GameResp;

public class DialogSubscriptionBuilder
    extends AbstractSubscriptionBuilder<DialogReqDto, DialogRespDto> {
    @Override
    protected String doBuildPath(String parentPath) {
        return parentPath + ".dialog";
    }

    @Override
    protected GameResp.Builder doBuildResp(GameResp.Builder builder, DialogRespDto domain) {
        return null;
    }

    @Override
    protected DialogReqDto extractReq(GameReq domain) {
        return null;
    }
}
