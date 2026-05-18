package icu.lyt0628.qs.core.domain.story;

import reactor.core.publisher.Mono;

public interface StoryPointFactory {
    // 执 需要id 和 type,对于服务器位置的故事点, 返回默认故事点，
    // 说明是纯客户端服务，没有数据，直接通过

    Mono<StoryPoint> getStoryPoint(String storyPointId);
}