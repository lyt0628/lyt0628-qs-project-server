package icu.lyt0628.qs.api;

import icu.lyt0628.qs.api.dto.PlayerInventoryReqDto;
import icu.lyt0628.qs.api.dto.PlayerInventoryRespDto;
import icu.lyt0628.qs.api.request.GameMessageConvertor;
import icu.lyt0628.qs.api.request.RequestContext;
import icu.lyt0628.qs.api.request.RequestHandler;
import icu.lyt0628.qs.api.request.ResponseContext;
import icu.lyt0628.qs.proto.GameReq;
import icu.lyt0628.qs.proto.GameResp;
import icu.lyt0628.qs.service.PlayerInventoryService;
import org.springframework.stereotype.Controller;
import reactor.core.publisher.Mono;

/**
 * 获取玩家仓库的所有物品的摘要数据
 */
@Controller
public class PlayerInventoryRequestHandler implements RequestHandler<PlayerInventoryReqDto, PlayerInventoryRespDto> {
    private final PlayerInventoryService playerInventoryService;

    public PlayerInventoryRequestHandler(PlayerInventoryService playerInventoryService) {
        this.playerInventoryService = playerInventoryService;
    }

    @Override
    public Mono<PlayerInventoryRespDto> handle(Object domain, RequestContext requestContext, ResponseContext responseContext) {
        return null;
    }

    @Override
    public GameMessageConvertor<PlayerInventoryReqDto, PlayerInventoryRespDto> getConvertor() {
        return null;
    }

    private static class   PlayerInventoryRequestMessageConvertor implements GameMessageConvertor<PlayerInventoryReqDto, PlayerInventoryRespDto>
    {
        @Override
        public PlayerInventoryReqDto convert(GameReq gameReq) {
            return null;
        }

        @Override
        public GameResp.Builder convert(GameResp.Builder builder, Object domain) {
            return null;
        }
    }
}
