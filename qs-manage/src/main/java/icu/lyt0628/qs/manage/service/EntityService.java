package icu.lyt0628.qs.manage.service;

import icu.lyt0628.qs.model.entity.Entity;
import icu.lyt0628.qs.model.math.Quaternion;
import icu.lyt0628.qs.model.math.Vector3;
import reactor.core.publisher.Mono;

/**
 * 实体服务
 * 注意区分实体id，和 记录id
 * 记录id 直接 用 id 表示， 具体实例的id 用 实例类型+Id 的名称表达
 * 实例表示运行时的一个对象，记录表示这个对象的某个具体状态的快照,
 * 遇到无法区分的情况下，就把记录id， 命名为 rid 或 recordId
 */
public interface EntityService {
    Mono<Entity> getById(String id);
    Mono<Entity> createEntity(Entity entity);
    Mono<Entity> setPosition(String entityId, Vector3 position);
    Mono<Entity> setRotation(String entityId, Quaternion rotation);
    Mono<Entity> setType(String id, String type);
    Mono<Entity> setEntityId(String id, String entityId);

}
