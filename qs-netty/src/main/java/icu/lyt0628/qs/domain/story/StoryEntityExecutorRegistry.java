package icu.lyt0628.qs.domain.story;

public interface StoryEntityExecutorRegistry {
    void register(String entityType, StoryEntityExecutor executor);
}
