package icu.lyt0628.qs.manage.service;

import icu.lyt0628.qs.model.story.Act;
import icu.lyt0628.qs.model.story.GameStory;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface GameStoryService {
    /**
     * 获取主线故事，浅
     */
    Mono<GameStory> getMainStory();

    /**
     * 创建一个新的主线故事的一幕
     */
    Mono<Act> createMainStoryAct();

    /**
     * 获取主线故事的所有幕，浅
     */
    Flux<Act> getMainStoryActs();

}
