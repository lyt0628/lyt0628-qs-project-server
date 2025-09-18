//package icu.lyt0628.qs.api;
//
//import icu.lyt0628.qs.api.builder.ChapterEventsSubscriptionBuilder;
//import icu.lyt0628.qs.api.builder.EventStoryPointsSubscriptionBuilder;
//import icu.lyt0628.qs.api.builder.GameChaptersSubscriptionBuilder;
//import icu.lyt0628.qs.api.dto.*;
//import icu.lyt0628.qs.api.stream.StreamSubscription;
//import icu.lyt0628.qs.constant.MessagePaths;
//import icu.lyt0628.qs.service.EventService;
//import icu.lyt0628.qs.service.GameStoryService;
//import icu.lyt0628.qs.stereotype.QSApi;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Scope;
//
//import java.util.LinkedList;
//
///**
// * 提供故事线查询
// */
//@Slf4j
//@QSApi
//public class StoryApi {
//    /**
//     * 查询事件的故事点配置
//     */
//    @Bean(MessagePaths.STORY_EVENT_POINTS)
//    @Scope("prototype")
//    public StreamSubscription eventPointsSubscription(EventStoryPointsSubscriptionBuilder subscriptionBuilder,
//                                                      EventService eventService){
//       var holder = subscriptionBuilder.build();
//       var subs = holder.subscription();
//
//       holder.reqFlux()
//               .map(EventStoryPointsReq::eventId)
//               .flatMap(eventId-> eventService.getEventStoryPoints(eventId)
//                       .collectList()
//                       .map(l->{
//                           log.debug("{}", l);
//                           return new EventStoryPointsResp(l);
//                       })
//                       .doOnNext(resp->{
//                           holder.respSink().tryEmitNext(new EventStoryPointsResp(new LinkedList<>()));
//                       }))
//               .subscribe();
//
//       return subs;
//    }
//
//    /**
//     * 查询章节的所有事件
//     */
//    @Bean(MessagePaths.CHAPTER_EVENTS)
//    @Scope("prototype")
//    public StreamSubscription getChapterEvents(ChapterEventsSubscriptionBuilder subscriptionBuilder,
//                                               GameStoryService gameStoryService){
//        var holder = subscriptionBuilder.build();
//        holder.reqFlux().map(ChapterEventsReq::chapterId)
//                .flatMap(chapterId-> gameStoryService.getChapterEvents(chapterId)
//                        .collectList()
//                        .map(ChapterEventsResp::new)
//                        .doOnNext(resp->holder.respSink().tryEmitNext(resp))
//                )
//                .subscribe();
//        return holder.subscription();
//    }
//
//    /**
//     * 查询故事线的所有章节
//     */
//    @Bean(MessagePaths.CHAPTERS)
//    @Scope("prototype")
//    public StreamSubscription getGameChapters(GameChaptersSubscriptionBuilder subscriptionBuilder,
//                                              GameStoryService gameStoryService){
//        var holder = subscriptionBuilder.build();
//        holder.reqFlux()
//                .flatMap(ignore-> gameStoryService.getAllChapters()
//                        .collectList()
//                        .map(GameChaptersResp::new)
//                        .doOnNext(resp->holder.respSink().tryEmitNext(resp)))
//                .subscribe();
//
//        return holder.subscription();
//    }
//}
