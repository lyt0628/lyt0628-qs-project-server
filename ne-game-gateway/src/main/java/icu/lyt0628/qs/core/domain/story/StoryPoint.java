package icu.lyt0628.qs.core.domain.story;

import reactor.core.publisher.Mono;

import java.util.List;

/**
 * 剩余工作是拾取和做角色
 */
public interface StoryPoint {
    List<String> getControlEntities();

    /**
     * 进入该故事层次
     */
    Mono<Void> entry(StoryPointContext context);

    /**
     * 完成故事层级完成的动作
     */
    Mono<Void> exit(StoryPointContext context);

    /**
     * 验证故事点是否完成
     */
    Mono<Boolean> verifyComplete(StoryPointContext context);

}
