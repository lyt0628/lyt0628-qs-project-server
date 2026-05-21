package icu.lyt0628.qs.core.service.entity;

import icu.lyt0628.qs.model.entity.InteractableNpc;
import reactor.core.publisher.Mono;

/**
 * Service 根 System 区别，
 * System 储存在 组件中的运行时数据，Service 只会操作数据库中的持久数据
 */
public interface InteractableNpcService {
    // TODO 根据玩家进度获取数据
    Mono<InteractableNpc> getByEntityRid(String entityId);

}
