package icu.lyt0628.qs.api;

import icu.lyt0628.qs.api.dto.PlayerStoryContextDto;
import icu.lyt0628.qs.api.dto.PlayerStoryContextReqDto;
import icu.lyt0628.qs.api.request.GameMessageConvertor;
import icu.lyt0628.qs.api.request.RequestContext;
import icu.lyt0628.qs.api.request.RequestHandler;
import icu.lyt0628.qs.api.request.ResponseContext;
import icu.lyt0628.qs.model.player.PlayerStoryContext;
import icu.lyt0628.qs.proto.GameReq;
import icu.lyt0628.qs.proto.GameResp;
import icu.lyt0628.qs.service.PlayerStoryContextService;
import org.springframework.stereotype.Controller;
import reactor.core.publisher.Mono;

@Controller
public class PlayerStoryContextRequestHandler implements RequestHandler<PlayerStoryContextReqDto, PlayerStoryContextDto> {
    private final PlayerStoryContextService playerStoryContextService;

    public PlayerStoryContextRequestHandler(PlayerStoryContextService playerStoryContextService) {
        this.playerStoryContextService = playerStoryContextService;
    }

    @Override
    public Mono<PlayerStoryContextDto> handle(Object domain, RequestContext requestContext, ResponseContext responseContext) {
        PlayerStoryContextReqDto data = (PlayerStoryContextReqDto) domain;

        return playerStoryContextService.getByPlayerId(data.getPlayerId())
                .map(PlayerStoryContextRequestHandler::convert);
    }

    private static PlayerStoryContextDto convert(PlayerStoryContext c) {
        PlayerStoryContextDto dto = new PlayerStoryContextDto();
        if(c.getCurrentAct() != null){
            dto.setCurrentAct(c.getCurrentAct());
        }
//        if(c.getCurrentChapter() != null){
//            dto.setCurrentChapter(c.getCurrentChapter());
//        }
//        if(c.getActiveEvents() != null && !c.getActiveEvents().isEmpty()){
//            dto.setActiveEvents(c.getActiveEvents());
//        }

        return dto;
    }


    private static final PlayerStoryContextRequestMessageConvertor convertor = new PlayerStoryContextRequestMessageConvertor();

    @Override
    public GameMessageConvertor<PlayerStoryContextReqDto, PlayerStoryContextDto> getConvertor() {
        return convertor;
    }

    private static class PlayerStoryContextRequestMessageConvertor
        implements GameMessageConvertor<PlayerStoryContextReqDto, PlayerStoryContextDto>
    {

        @Override
        public PlayerStoryContextReqDto convert(GameReq gameReq) {
            var data = new PlayerStoryContextReqDto();
            data.setPlayerId(gameReq.getReference());
            return data;
        }

        @Override
        public GameResp.Builder convert(GameResp.Builder builder, Object domain) {


            return builder;
        }
    }
}
