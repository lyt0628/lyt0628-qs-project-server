package icu.lyt0628.qs.core.domain.character;

import icu.lyt0628.qs.engine.GameObject;
import reactor.core.publisher.Mono;

public interface CharacterInitializer {
    /**
     * INFO 工厂内部创建 GO
     */
    Mono<Void> initialize(GameObject go);
}
