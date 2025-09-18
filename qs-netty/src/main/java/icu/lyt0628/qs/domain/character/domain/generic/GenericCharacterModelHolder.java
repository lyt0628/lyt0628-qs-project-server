package icu.lyt0628.qs.domain.character.domain.generic;

import icu.lyt0628.qs.core.world.components.ObjectBehaviourBase;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 这里的组件 解决视图和数据领域表现 这两个问题
 * 角色的构建不可重入，所以只能有 getter 方法
 */
@Getter
@RequiredArgsConstructor
public class GenericCharacterModelHolder extends ObjectBehaviourBase {
    private final GenericCharacterModel characterModel;
}
