package icu.lyt0628.qs.api.event_ack;

import icu.lyt0628.qs.proto.GameReq;
import icu.lyt0628.qs.proto.GameResp;

public interface GameEventMessageConvertor<TReq, TResp> {
    TResp convert(GameReq gameReq);

    GameResp.Builder convert(GameResp.Builder builder, TReq domain);
}