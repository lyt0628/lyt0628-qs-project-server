package icu.lyt0628.qs.core.domain.character;

import reactor.core.publisher.Mono;
import top.kzre.neframework.engine.GameObject;

public interface CharacterInitializer {
    /**
     * INFO 工厂内部创建 GO
     */
    Mono<Void> initialize(GameObject go);
}
