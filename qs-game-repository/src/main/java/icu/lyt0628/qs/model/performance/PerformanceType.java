package icu.lyt0628.qs.model.performance;

/**
 * 项目支持的表演类型
 */
public enum PerformanceType {
    /**
     * 对话表演
     */
    DIALOG,
    /**
     * 使用 Unity Timeline 搭建的过场动画表演
     */
    UNITY_TIMELINE,
    /**
     * 挂载点实例化表演
     */
    INSTANTIATION,
    /**
     * 队列动画片段表演
     */
    QUEUE_ANIMATION_CLIP,
    /**
     * 队列动画控制器表演
     */
    QUEUE_ANIMATION_CONTROLLER,
    /**
     * 逻辑完全独立的 HUD 表演
     */
    STANDALONE_HUD,
    CINEMACHINE,
    TEXT,
    ENTITY_ANIMATION_CLIP,
}