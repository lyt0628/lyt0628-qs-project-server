//package icu.lyt0628.qs.api;
//
//import icu.lyt0628.qs.api.dto.PlayerStoryProgressReqDto;
//import icu.lyt0628.qs.api.dto.PlayerStoryProgressRespDto;
//import icu.lyt0628.qs.api.request.GameMessageConvertor;
//import icu.lyt0628.qs.api.request.RequestContext;
//import icu.lyt0628.qs.api.request.RequestHandler;
//import icu.lyt0628.qs.api.request.ResponseContext;
//import icu.lyt0628.qs.proto.GameReq;
//import icu.lyt0628.qs.proto.GameResp;
//import org.springframework.stereotype.Controller;
//import reactor.core.publisher.Mono;
//import top.kzre.neframework.core.Entity;
//
///**
// * 请求玩家的故事进度
// */
//@Controller
//public class PlayerStoryProgressRequestHandler
//    implements RequestHandler<PlayerStoryProgressReqDto,
//        PlayerStoryProgressRespDto> {
//    @Override
//    public Mono<PlayerStoryProgressRespDto> handle(Object domain, RequestContext requestContext, ResponseContext responseContext) {
//        Entity client = requestContext.getClient();
////        Player player = client.getComponent(PlayerHolder.class).getPlayer();
////        var pid = player.getId(); // 根据玩家id， 其故事进度
//
//
//        return Mono.just(new PlayerStoryProgressRespDto());
//    }
//
//    private static final PlayerStoryProgressMessageConvertor convertor = new PlayerStoryProgressMessageConvertor();
//    @Override
//    public GameMessageConvertor<PlayerStoryProgressReqDto, PlayerStoryProgressRespDto> getConvertor() {
//        return convertor;
//    }
//
//    private static class PlayerStoryProgressMessageConvertor implements GameMessageConvertor<PlayerStoryProgressReqDto,
//            PlayerStoryProgressRespDto>
//    {
//
//        @Override
//        public PlayerStoryProgressReqDto convert(GameReq gameReq) {
//            return new PlayerStoryProgressReqDto();
//        }
//
//        @Override
//        public GameResp.Builder convert(GameResp.Builder gameResp, Object domain) {
//            return gameResp;
//        }
//    }
//}
