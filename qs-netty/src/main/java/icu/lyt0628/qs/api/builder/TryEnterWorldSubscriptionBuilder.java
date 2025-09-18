package icu.lyt0628.qs.api.builder;

import icu.lyt0628.qs.proto.GameReq;
import icu.lyt0628.qs.proto.GameResp;
import icu.lyt0628.qs.stereotype.QSBuilder;

/**
 * 玩家尝试进入大世界的消息.
 * Req，玩家请求进入大世界.
 * Resp， Unused
 */
@QSBuilder
public class TryEnterWorldSubscriptionBuilder
        extends AbstractSubscriptionBuilder<Object, Object> {
    @Override
    protected String doBuildPath(String parentPath) {
        return parentPath + ".try_enter_world";
    }

    @Override
    protected GameResp.Builder doBuildResp(GameResp.Builder builder, Object domain) {
        return null;
    }


    @Override
    protected Object extractReq(GameReq domain) {
        return new Object();
    }
}
