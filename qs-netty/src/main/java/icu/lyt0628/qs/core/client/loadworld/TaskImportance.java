package icu.lyt0628.qs.core.client.loadworld;

public enum TaskImportance {
    /**
     * 加载大世界必须的任务，如果失败，就没法进入大世界
     */
    REQUIRED,
    /**
     * 不是必须的任务
     */
    UNREQUITED,
}
