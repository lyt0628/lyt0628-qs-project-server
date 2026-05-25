package icu.lyt0628.qs.core.domain.story;

import top.kzre.neframework.core.Entity;

/**
 * 当前故事层级上下文
 */
public interface StoryLayerContext {
    /**
     * 当前故事id
     */
    String getStoryId();

    /**
     * 当层层级执行的幕id
     */
    String getActId();

    String getChapterGraphId();

    String getChapterId();

    /**
     * 事件id，如果正在处理高于事件的层级则是null
     */
    String getEventId();

    /**
     * 进行当前故事层次的玩家id
     */
    String getPlayerId();

    /**
     * client 用来暴露运行时环境
     */
    Entity getClient();


}
