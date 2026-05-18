//package icu.lyt0628.qs.api;
//
//import icu.lyt0628.qs.api.dto.EventDto;
//import icu.lyt0628.qs.api.dto.EventReqDto;
//import icu.lyt0628.qs.api.request.GameMessageConvertor;
//import icu.lyt0628.qs.api.request.RequestContext;
//import icu.lyt0628.qs.api.request.RequestHandler;
//import icu.lyt0628.qs.api.request.ResponseContext;
//import icu.lyt0628.qs.api.util.DtoUtils;
//import icu.lyt0628.qs.core.service.story.EventService;
//import icu.lyt0628.qs.model.story.*;
//import icu.lyt0628.qs.proto.GameReq;
//import icu.lyt0628.qs.proto.GameResp;
//import icu.lyt0628.qs.proto.model.story.v1.UntilDefeatStoryPointData;
//import icu.lyt0628.qs.proto.model.story.v1.UntilInteractionStoryPointData;
//import icu.lyt0628.qs.proto.model.story.v1.UntilPositionStoryPointData;
//import icu.lyt0628.qs.proto.model.v1.Transform;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.stereotype.Controller;
//import reactor.core.publisher.Mono;
//
//import java.util.ArrayList;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//
///**
// * 获取游戏事件的故事点
// */
//@Slf4j
//@Controller
//public class EventRequestHandler implements RequestHandler<EventReqDto, EventDto> {
//    private static final GameMessageConvertor<EventReqDto, EventDto> convertor = new EventStoriesMessageConvertor();
//    private final EventService eventService;
//
//    public EventRequestHandler(EventService eventService) {
//        this.eventService = eventService;
//
//    }
//
//    @Override
//    public Mono<EventDto> handle(Object domain, RequestContext requestContext, ResponseContext responseContext) {
//        EventReqDto req= (EventReqDto) domain;
//
//        return Mono.just(req.eventId())
//                .flatMap(eventId-> eventService.getStoryPointsByEventId(eventId)
//                        .collectList()
//                        .map(l->{
//                            log.debug("{}", l);
//                            return new EventDto(l);
//                        }));
//    }
//
//    @Override
//    public GameMessageConvertor<EventReqDto, EventDto> getConvertor() {
//        return convertor;
//    }
//
//    private static final class  EventStoriesMessageConvertor
//        implements GameMessageConvertor<EventReqDto, EventDto>
//    {
//
//        @Override
//        public EventReqDto convert(GameReq gameReq) {
//            var eventId = gameReq.getEventStoryPointsReq().getEventId();
//
//            return new EventReqDto(eventId);
//        }
//
//        @Override
//        public GameResp.Builder convert(GameResp.Builder builder, Object domain) {
//            EventDto resp = (EventDto) domain;
//            List<StoryPoint> storyPoints = resp.storyPoints();
//            List<icu.lyt0628.qs.proto.model.story.v1.StoryPoint> storyPointsResp = new ArrayList<>();
//            for (StoryPoint point : storyPoints) {
//                var id = point.getId();
//                var type = point.getType();
//                var adjustIds = point.getAdjacentIds();
//
//                var initTransMap = new HashMap<String, Transform>();
//                for (Map.Entry<String, icu.lyt0628.qs.model.math.Transform> tran : point.getInitTransforms().entrySet()) {
//                    initTransMap.put(tran.getKey(), DtoUtils.convert(tran.getValue()));
//                }
//
//                var finalTransMap = new HashMap<String, Transform>();
//                for (Map.Entry<String, icu.lyt0628.qs.model.math.Transform> tran : point.getFinalTransforms().entrySet()) {
//                    finalTransMap.put(tran.getKey(), DtoUtils.convert(tran.getValue()));
//                }
//
//                var dataBuilder = icu.lyt0628.qs.proto.model.story.v1.StoryPoint.newBuilder()
//                        .setId(id).setType(DtoUtils.convert(type))
//                        .putAllInitTransforms(initTransMap)
//                        .putAllFinalTransforms(finalTransMap)
//                        .addAllControlEntities(point.getControlEntities())
//                        .addAllAdjacentNodeIds(adjustIds);
//                switch (point) {
//                    case PerformanceStoryPoint ignored -> storyPointsResp.add(dataBuilder
////                            .setPerformanceId(performanceStoryPoint.getPerfId())
////                                    .setPerfTreeId(performanceStoryPoint.getPerfTreeId() == null ? "" : performanceStoryPoint.getPerfTreeId())
//                            .build());
//                    case UntilDefeatStoryPoint untilDefeatStoryPoint -> storyPointsResp.add(dataBuilder
//                            .setUntilDefeatStoryPointData(UntilDefeatStoryPointData.newBuilder()
//                                    .addAllTargetIds(untilDefeatStoryPoint.getTargetIds())
//                                    .build())
//                            .build());
//                    case UntilInteractionStoryPoint untilInteractionStoryPoint -> storyPointsResp.add(dataBuilder
//                            .setUntilInteractionStoryPointData(UntilInteractionStoryPointData.newBuilder()
//                                    .addAllInteractionIds(untilInteractionStoryPoint.getInteractionIds())
//                                    .build())
//                            .build());
//                    case UntilPositionStoryPoint untilPositionStoryPoint -> storyPointsResp.add(dataBuilder
//                            .setUntilPositionStoryPointData(UntilPositionStoryPointData.newBuilder()
//                                    .setPosition(DtoUtils.convert(untilPositionStoryPoint.getPos()))
//                                    .setDistance(untilPositionStoryPoint.getDistance())
//                                    .build())
//                            .build());
//                    default -> {
//                    }
//                }
//            }
//            builder.setEventStoryPointsResp(icu.lyt0628.qs.proto.msg.v1.EventStoryPointsResp.newBuilder()
//                    .addAllStoryPoints(storyPointsResp)
//                    .build());
//            return builder;
//        }
//    }
//}
