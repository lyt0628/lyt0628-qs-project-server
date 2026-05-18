//package icu.lyt0628.qs.api.builder;
//
//import icu.lyt0628.qs.api.dto.EventDto;
//import icu.lyt0628.qs.api.dto.EventReqDto;
//import icu.lyt0628.qs.api.util.DtoUtils;
//import icu.lyt0628.qs.model.story.PerformanceStoryPoint;
//import icu.lyt0628.qs.model.story.StoryPoint;
//import icu.lyt0628.qs.proto.GameReq;
//import icu.lyt0628.qs.proto.GameResp;
//import org.springframework.context.annotation.Scope;
//import org.springframework.stereotype.Component;
//
//import java.util.ArrayList;
//import java.util.List;
//
///**
// * 构建 请求获取 事件故事点的消息订阅
// */
//@Component
//@Scope("prototype")
//public class EventStoryPointsSubscriptionBuilder
//extends AbstractSubscriptionBuilder<EventReqDto, EventDto> {
//    @Override
//    protected String doBuildPath(String parentPath) {
//        return parentPath+".event_story_points";
//    }
//
//    @Override
//    protected GameResp.Builder doBuildResp(GameResp.Builder builder, EventDto domain) {
//        List<StoryPoint> storyPoints = domain.storyPoints();
//        List<icu.lyt0628.qs.proto.model.story.v1.StoryPoint> storyPointsResp = new ArrayList<>();
//        for (StoryPoint point : storyPoints) {
//            var id = point.getId();
//            var type = point.getType();
//            var adjustIds = point.getAdjacentIds();
//            if(point instanceof PerformanceStoryPoint performanceStoryPoint){
//                var perfId = performanceStoryPoint.getPerfId();
//                var spb = icu.lyt0628.qs.proto.model.story.v1.StoryPoint.newBuilder()
//                        .setId(id).setType(DtoUtils.convert(type))
//                        .setPerformanceId(perfId);
//                for (int i = 0; i < adjustIds.size(); i++) {
//                    spb.setAdjacentNodeIds(i, adjustIds.get(i));
//                }
//                storyPointsResp.add(spb.build());
//            }
//        }
//        var epb = icu.lyt0628.qs.proto.msg.v1.EventStoryPointsResp.newBuilder();
//        for (int i = 0; i < storyPointsResp.size(); i++) {
//            epb.setStoryPoints(i, storyPointsResp.get(i));
//        }
//        builder.setEventStoryPointsResp(epb.build());
//        return builder;
//    }
//
//    @Override
//    protected EventReqDto extractReq(GameReq domain) {
//        var eventId = domain.getEventStoryPointsReq().getEventId();
//
//        return new EventReqDto(eventId);
//    }
//
//}
