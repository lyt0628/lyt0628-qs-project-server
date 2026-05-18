package icu.lyt0628.qs.model.quest;

public enum QuestState {
    LOCKED,      // 锁定（未满足前置任务条件，无法接取）
    NOT_STARTED,   // 未接取
    ACTIVE,       // 进行中
    COMPLETED,    // 已完成（待领奖）
    CLAIMED,      // 已领奖
    FAILED,       // 失败（可选）
    EXPIRED       // 过期（日常任务超时）
}
