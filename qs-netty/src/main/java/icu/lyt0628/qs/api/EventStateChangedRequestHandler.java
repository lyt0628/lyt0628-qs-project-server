//package icu.lyt0628.qs.api;
//
//import icu.lyt0628.qs.api.dto.EventStateChangedReqDto;
//import icu.lyt0628.qs.api.dto.EventStateChangedRespDto;
//import icu.lyt0628.qs.api.request.GameMessageConvertor;
//import icu.lyt0628.qs.api.request.RequestContext;
//import icu.lyt0628.qs.api.request.RequestHandler;
//import icu.lyt0628.qs.api.request.ResponseContext;
//import icu.lyt0628.qs.core.domain.story.story_point.StoryPoint;
//import icu.lyt0628.qs.core.domain.story.story_point.StoryPointModel;
//import icu.lyt0628.qs.core.domain.story.story_point.StoryPointModelImpl;
//import icu.lyt0628.qs.core.domain.story.story_point.factory.StoryPointFactory;
//import icu.lyt0628.qs.core.service.player.story.PlayerStoryLifecyclesService;
//import org.springframework.stereotype.Controller;
//import reactor.core.publisher.Mono;
//
///**
// * 事件完成或者取得进展的时候通知服务器
// */
//@Controller
//public class EventStateChangedRequestHandler
//implements RequestHandler<EventStateChangedReqDto, EventStateChangedRespDto> {
//
//    private final PlayerStoryLifecyclesService playerStoryLifecyclesService;
//
//    public EventStateChangedRequestHandler(PlayerStoryLifecyclesService playerStoryLifecyclesService) {
//        this.playerStoryLifecyclesService = playerStoryLifecyclesService;
//    }
//
//    @Override
//    public Mono<EventStateChangedRespDto> handle(Object domain, RequestContext requestContext, ResponseContext responseContext) {
//        EventStateChangedReqDto req = (EventStateChangedReqDto) domain;
//        var client = requestContext.getClient();
//        // API 层尽量简单，这些行动移动到System 层实现
//        var storyPointFactory = client.requireComponent(StoryPointFactory.class);
//        StoryPointModel spModel = new StoryPointModelImpl("");
//        StoryPoint storyPoint = storyPointFactory.getStoryPoint(spModel);
//        // 校验故事变更
//
//        playerStoryLifecyclesService.entryStoryPoint(client, "", "").subscribe();
//        storyPoint.entry(null);
//        return Mono.just(new EventStateChangedRespDto());
//    }
//
//    @Override
//    public GameMessageConvertor<EventStateChangedReqDto, EventStateChangedRespDto> getConvertor() {
//        return null;
//    }
//    // 事件状态发生改变后，服务器向客户发送下一个事件或者故事点的初始化指令
//    // 客户端受到确认后才启动下一个事件或故事点
//    // 当收到了客户端的请求进入故事点1之后，我们需要做什么事情
//    /// 首先检查是否确实应该进入故事点
//    /// 然后执行进入故事点所需要的变更
//    /// 然后返回给客户端确认
//
//
//}
