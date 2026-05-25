package icu.lyt0628.qs.core.model;

/**
 * 玩家对任务可执行的操作枚举。
 * 与 PlayerQuestService 等接口中的方法对应，用于客户端请求路由或权限校验。
 */
public enum PlayerQuestAction {
    /**
     * 接取任务
     */
    ACCEPT,
    /**
     * 放弃任务
     */
    ABANDON,
    /**
     * 领取奖励
     */
    CLAIM_REWARD,
    /**
     * 追踪任务
     */
    TRACE,
    /**
     * 取消追踪
     */
    UNTRACE,
}