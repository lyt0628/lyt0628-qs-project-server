package icu.lyt0628.qs.domain.character.domain.generic.config.factory;

import icu.lyt0628.qs.core.world.components.GameObject;
import reactor.core.publisher.Mono;

/**
 * 工厂不应该影响状态
 */
public interface GenericCharacterFactory {
    Mono<GameObject> getCharacter(GameObject entry);
}
