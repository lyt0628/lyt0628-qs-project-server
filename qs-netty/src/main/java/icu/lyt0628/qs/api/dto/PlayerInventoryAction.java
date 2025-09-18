package icu.lyt0628.qs.api.dto;

/**
 * 仅仅用于 API 层来定位服务，属于Dto
 */
public enum PlayerInventoryAction {
    /**
     * 丢弃物品
     */
    DUMP,
    /**
     * 使用操作，泛用
     * 对于武器或者防具就是装备，如果已经装备就是卸载
     * 如果是 道具等消耗品，就是使用道具
     * 如果是书籍就是阅读它(消息被服务器丢弃)
     */
    USE,
}
