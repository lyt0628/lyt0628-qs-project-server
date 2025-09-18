package icu.lyt0628.qs.domain.story;

import icu.lyt0628.qs.core.world.components.GameObject;

/**
 * 由外部实现的约定，为故事点控制实体做逻辑.
 */
public interface StoryEntityExecutor {
    void beginControl(GameObject go);
    void endControl(GameObject go);
}
