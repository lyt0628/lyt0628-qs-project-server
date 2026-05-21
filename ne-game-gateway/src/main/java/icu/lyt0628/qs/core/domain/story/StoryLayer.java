package icu.lyt0628.qs.core.domain.story;

import reactor.core.publisher.Mono;

/**
 * 故事层次基类， 故事层次对象用于处理该故事层级进入以及完成时候的动作.
 * 故事点作为唯一一个不稳定的故事层级单独列一个接口
 */
public interface StoryLayer {
    /**
     * 进入该故事层次
     */
    Mono<Void> entry(StoryLayerContext context);

    /**
     * 完成故事层级完成的动作
     */
    Mono<Void> exit(StoryLayerContext context);

    /**
     * 验证故事点是否完成
     */
    Mono<Boolean> verifyComplete(StoryLayerContext context);

}
