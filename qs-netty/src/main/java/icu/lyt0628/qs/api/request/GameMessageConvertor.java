package icu.lyt0628.qs.api.request;

import icu.lyt0628.qs.proto.GameReq;
import icu.lyt0628.qs.proto.GameResp;

public interface GameMessageConvertor<TReq, TResp> {
    TReq convert(GameReq gameReq);
    GameResp.Builder convert(GameResp.Builder builder, Object domain);
}
// 等待客户端的Spawn响应