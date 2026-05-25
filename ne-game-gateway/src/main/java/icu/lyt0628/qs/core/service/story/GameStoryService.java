package icu.lyt0628.qs.core.service.story;

import icu.lyt0628.qs.model.story.GameStory;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * 整个层次有 gamestory->chapter->event->storypoint
 * 其中 gamestory 和 event 是聚合根层次
 */
public interface GameStoryService {
    /**
     * 获取所有的故事线
     */
    Flux<GameStory> getAllStories();

    Mono<GameStory> getById(String id);
}
