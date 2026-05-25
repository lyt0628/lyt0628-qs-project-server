package icu.lyt0628.qs.core.domain.story;

import top.kzre.neframework.engine.GameObject;

/**
 * 由外部实现的约定，为故事点控制实体做逻辑.
 */
public interface StoryEntityExecutor {
    void beginControl(GameObject go);

    void endControl(GameObject go);
}
