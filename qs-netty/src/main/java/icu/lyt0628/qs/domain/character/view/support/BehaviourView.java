package icu.lyt0628.qs.domain.character.view.support;

import icu.lyt0628.qs.domain.character.domain.generic.config.factory.CharacterCreationContext;
import icu.lyt0628.qs.domain.character.domain.generic.config.factory.CharacterInitializationContext;

/**
 * 行为模组拥有对状态进行拓展的能力。
 * 每个行为模组统一维护一些状态来执行自己的行为
 */
public interface BehaviourView {
    void onBuildCharacter(CharacterCreationContext ctx) throws Exception;
    void onCharacterInitialized(CharacterInitializationContext context);
}
