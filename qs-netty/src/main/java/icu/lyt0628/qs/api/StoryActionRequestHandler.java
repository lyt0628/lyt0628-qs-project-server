//package icu.lyt0628.qs.api;
//
//import icu.lyt0628.qs.api.dto.StoryActionReqDto;
//import icu.lyt0628.qs.api.dto.StoryActionRespDto;
//import icu.lyt0628.qs.api.request.GameMessageConvertor;
//import icu.lyt0628.qs.api.request.RequestContext;
//import icu.lyt0628.qs.api.request.RequestHandler;
//import icu.lyt0628.qs.api.request.ResponseContext;
//import icu.lyt0628.qs.core.service.player.story.PlayerStoryLifecyclesService;
//import icu.lyt0628.qs.proto.GameReq;
//import icu.lyt0628.qs.proto.GameResp;
//import icu.lyt0628.qs.proto.model.story.v1.StoryAction;
//import icu.lyt0628.qs.proto.msg.v1.CS_StoryAction;
//import org.apache.commons.lang3.StringUtils;
//import org.springframework.stereotype.Controller;
//import reactor.core.publisher.Mono;
//import top.kzre.neframework.core.Entity;
//
///**
// * 故事发展进行的api
// * TODO 确实地保证故事发展被持久化
// * TODO 根据故事的发展进入刷新大世界
// * TODO 为大世界物体的 Spawn 加入 AOI 装饰器
// */
//@Controller
//public class StoryActionRequestHandler implements RequestHandler<StoryActionReqDto, StoryActionRespDto> {
//    private final PlayerStoryLifecyclesService playerStoryLifecyclesService;
//
//    public StoryActionRequestHandler(PlayerStoryLifecyclesService playerStoryLifecyclesService) {
//        this.playerStoryLifecyclesService = playerStoryLifecyclesService;
//    }
//
//    @Override
//    public Mono<StoryActionRespDto> handle(Object domain, RequestContext requestContext, ResponseContext responseContext) {
//        StoryActionReqDto data = (StoryActionReqDto) domain;
//        Entity client = requestContext.getClient();
//        icu.lyt0628.qs.api.dto.StoryAction action = data.getAction();
//        Mono<Void> storyAction;
//        switch (action) { // 目前还不考虑持久化进度，先应用故事点就好
//            case ENTRY_STORY_POINT -> storyAction = playerStoryLifecyclesService.entryStoryPoint(client, data.getContextId(), data.getId());
//            case EXIT_STORY_POINT -> storyAction = playerStoryLifecyclesService.exitStoryPoint(client, data.getContextId(), data.getId());
//            case ENTRY_EVENT -> storyAction = playerStoryLifecyclesService.entryEvent(client, data.getContextId(), data.getId());
//            case EXIT_EVENT -> storyAction = playerStoryLifecyclesService.exitEvent(client, data.getContextId(), data.getId());
//            case ENTRY_CHAPTER -> storyAction = playerStoryLifecyclesService.entryChapter(client, data.getContextId(), data.getId());
//            case EXIT_CHAPTER -> storyAction = playerStoryLifecyclesService.exitChapter(client, data.getContextId(), data.getId());
//            case ENTRY_ACT -> storyAction = playerStoryLifecyclesService.entryAct(client, data.getContextId(), data.getId());
//            case EXIT_ACT -> storyAction = playerStoryLifecyclesService.exitAct(client, data.getContextId(), data.getId());
//            case ENTRY_STORY -> storyAction = playerStoryLifecyclesService.entryStory(client, data.getId());
//            case EXIT_STORY -> storyAction = playerStoryLifecyclesService.exitStory(client, data.getId());
//            case null, default -> storyAction = Mono.empty();
//        }
//        return storyAction.then(Mono.just(new StoryActionRespDto()));
//    }
//
//    private static final StoryActionMessageConvertor convertor = new StoryActionMessageConvertor();
//    @Override
//    public GameMessageConvertor<StoryActionReqDto, StoryActionRespDto> getConvertor() {
//        return convertor;
//    }
//
//    private static class  StoryActionMessageConvertor implements GameMessageConvertor<StoryActionReqDto, StoryActionRespDto>
//    {
//
//        @Override
//        public StoryActionReqDto convert(GameReq gameReq) {
//            CS_StoryAction dto = gameReq.getCsStoryAction();
//
//            StoryActionReqDto data = new StoryActionReqDto();
//            data.setAction(convert(dto.getAction()));
//            data.setId(dto.getId());
//            if(StringUtils.isNotBlank(dto.getContextId() )){
//                data.setContextId(dto.getContextId());
//            }
//
//            return data;
//        }
//
//        @Override
//        public GameResp.Builder convert(GameResp.Builder builder, Object domain) {
//            return builder;
//        }
//
//        private static icu.lyt0628.qs.api.dto.StoryAction convert(StoryAction action){
//            return switch (action) {
//                case STORY_ACTION_ENTRY_STORY -> icu.lyt0628.qs.api.dto.StoryAction.ENTRY_STORY;
//                case STORY_ACTION_COMPLETE_STORY -> icu.lyt0628.qs.api.dto.StoryAction.EXIT_STORY;
//                case STORY_ACTION_ENTRY_ACT -> icu.lyt0628.qs.api.dto.StoryAction.ENTRY_ACT;
//                case STORY_ACTION_COMPLETE_ACT -> icu.lyt0628.qs.api.dto.StoryAction.EXIT_ACT;
//                case STORY_ACTION_ENTRY_CHAPTER -> icu.lyt0628.qs.api.dto.StoryAction.ENTRY_CHAPTER;
//                case STORY_ACTION_COMPLETE_CHAPTER -> icu.lyt0628.qs.api.dto.StoryAction.EXIT_CHAPTER;
//                case STORY_ACTION_ENTRY_EVENT -> icu.lyt0628.qs.api.dto.StoryAction.ENTRY_EVENT;
//                case STORY_ACTION_COMPLETE_EVENT -> icu.lyt0628.qs.api.dto.StoryAction.EXIT_EVENT;
//                case StORY_ACTION_ENTRY_STORY_POINT -> icu.lyt0628.qs.api.dto.StoryAction.ENTRY_STORY_POINT;
//                case STORY_ACTION_COMPLETE_STORY_POINT -> icu.lyt0628.qs.api.dto.StoryAction.EXIT_STORY_POINT;
//                case null, default -> null;
//            };
//        }
//    }
//}
