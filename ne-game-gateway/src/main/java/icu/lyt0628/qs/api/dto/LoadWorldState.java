package icu.lyt0628.qs.api.dto;

public enum LoadWorldState {
    /**
     * 加载大世界成功，进入大世界
     */
    SUCCESS,
    /**
     * 加载大世界失败，进入异常流
     */
    FAULT,
    /**
     * 大世界初始化进行中
     */
    IN_PROGRESS,
}
