package icu.lyt0628.qs.repo;

import icu.lyt0628.qs.model.entity.Entity;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Flux;

public interface EntityRepo extends ReactiveMongoRepository<Entity, String> {
    // 记录id， 或者是 实体id+tag 两者分布都能唯一确定实体的状态
    // 故事线进度中用的是记录 id

    Flux<Entity> findByType(String tag);

    Flux<Entity> findByPrefab(String prefab);
}
