package icu.lyt0628.qs.domain.story;

import icu.lyt0628.qs.common.ecs.Entity;

public interface StoryPointContext {
    /**
     * 获取故事点所属的事件id
     */
    String getEventId();
    /**
     * 当前故事故事点的id
     */
    String getId();


    /**
     * client 用来暴露运行时环境
     */
    Entity getClient();

}
