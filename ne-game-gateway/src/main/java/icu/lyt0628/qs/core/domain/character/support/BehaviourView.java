package icu.lyt0628.qs.core.domain.character.support;

import icu.lyt0628.qs.core.domain.character.CharacterCreationContext;
import icu.lyt0628.qs.core.domain.character.CharacterInitializationContext;

/**
 * 行为模组拥有对状态进行拓展的能力。
 * 每个行为模组统一维护一些状态来执行自己的行为
 */
public interface BehaviourView {
    void onBuildCharacter(CharacterCreationContext ctx) throws Exception;

    void onCharacterInitialized(CharacterInitializationContext context);
}
