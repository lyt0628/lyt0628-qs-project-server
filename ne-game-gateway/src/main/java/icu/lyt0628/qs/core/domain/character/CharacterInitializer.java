package icu.lyt0628.qs.core.domain.character;

import top.kzre.neframework.engine.GameObject;
import reactor.core.publisher.Mono;

public interface CharacterInitializer {
    /**
     * INFO 工厂内部创建 GO
     */
    Mono<Void> initialize(GameObject go);
}
