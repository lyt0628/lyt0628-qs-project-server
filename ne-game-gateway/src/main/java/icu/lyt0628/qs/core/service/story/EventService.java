package icu.lyt0628.qs.core.service.story;

import icu.lyt0628.qs.model.story.Event;
import icu.lyt0628.qs.model.story.StoryPoint;
import icu.lyt0628.qs.model.util.Pair;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * 故事点是事件的聚合结构，因此不度络作故事点
 */
public interface EventService {
    /**
     * 获取Event的meta信息
     */
    Mono<Event> getById(String id);

    Flux<Pair<String, String>> getEdgesBySourceId(String eventId);

    Flux<Event> getAllBySourceId(String eventId);

    Mono<String> getRootStoryPointIdByEventId(String eventId);

    /**
     * 获取平铺结构的事件故事点meta信息
     */
    Flux<StoryPoint> getStoryPointsByEventId(String id);

    /**
     * 事件是否是章节的结尾。
     */
    Mono<Boolean> isFinalEvent(String id);
}
