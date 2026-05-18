package icu.lyt0628.qs.core.domain.story.story_point;

import icu.lyt0628.qs.core.client.spawn.SpawnService;

/**
 * 上下文有两个作用，
 * 一是封装状态
 * 二是隔离全局，防止依赖扩散
 * z在需求明确的情况下可以使用子类沙盒模式，
 * 但这里显然不不行，我们需求并不确定。用上下文来防止依赖扩散
 */
public interface StoryPointContext {
    /**
     *
     */
    SpawnService getWorldMaintainer();
}
