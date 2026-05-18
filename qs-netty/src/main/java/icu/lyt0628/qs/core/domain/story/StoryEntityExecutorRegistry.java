package icu.lyt0628.qs.core.domain.story;

public interface StoryEntityExecutorRegistry {
    void register(String entityType, StoryEntityExecutor executor);
}
