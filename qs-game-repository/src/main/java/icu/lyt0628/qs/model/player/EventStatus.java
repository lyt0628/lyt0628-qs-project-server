package icu.lyt0628.qs.model.player;

/**
 * 事件的状态，不是高性能场景，用枚举类就好
 */
public enum EventStatus {
    /**
     * 事件激活，但是没有完成
     */
    ACTIVE,
    /**
     * 事件完成
     */
    COMPLETE,

}
