package icu.lyt0628.qs.model.quest;

public enum AcceptableQuestImplementType {
    /**
     * 使用事件控制的任务，用于执行短任务，
     * 无进度保存
     */
    EVENT,
    /***
     * 使用章节控制的任务，用于执行简单长任务。
     * 有任务进度保存
     */
    CHAPTER,
    /**
     * 用故事控制的任务，用于笞刑复杂长任务。
     * 当存在子步骤有并行的任务目标时候使用。
     * 有任务进度保存。
     * 保留，一般不会使用到这个
     */
    STORY,
}
