package icu.lyt0628.qs.core.domain.story.story_point;

/**
 * 服务器的 domain 除非确实复杂，否则不用 建造者
 */
public interface StoryPointModel {
    /**
     * String 类型Tag 用于分发故事点
     */
    String getTag();

}
