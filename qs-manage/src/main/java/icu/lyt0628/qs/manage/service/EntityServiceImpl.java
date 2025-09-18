package icu.lyt0628.qs.manage.service;

import icu.lyt0628.qs.model.entity.Entity;
import icu.lyt0628.qs.model.entity.NoSuchEntityException;
import icu.lyt0628.qs.model.math.Quaternion;
import icu.lyt0628.qs.model.math.Vector3;
import icu.lyt0628.qs.model.prefab.NoSuchPrefabException;
import icu.lyt0628.qs.repo.EntityRepo;
import icu.lyt0628.qs.repo.PrefabRepo;
import org.apache.logging.log4j.util.Strings;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class EntityServiceImpl implements EntityService{
    private final EntityRepo entityRepo;
    private final PrefabRepo prefabRepo;


    public EntityServiceImpl(EntityRepo entityRepo, PrefabRepo prefabRepo) {
        this.entityRepo = entityRepo;
        this.prefabRepo = prefabRepo;
    }

    @Override
    public Mono<Entity> getById(String id) {
        return entityRepo.findById(id)
                .switchIfEmpty(Mono.error(new NoSuchEntityException(id)));
    }

    @Override
    public Mono<Entity> createEntity(Entity entity) {
        String tag = entity.getType();
        if(Strings.isBlank(tag)){
            throw new IllegalArgumentException("entity tag cannot be blank");
        }

        return prefabRepo.existsById(entity.getPrefab())
                .flatMap(b->{
                    if(!b){
                        throw new NoSuchPrefabException(entity.getPrefab());
                    }else {
                        // TODO 检查实体 tag， 通过配置文件配置可用 tag

                        // 静态生产资源直接使用数据库 id 就好， 因为既不用考虑并发，也不用考虑分布式
                        // id 先使用 简单UUID 生成就好
//                        entity.setId(UUID.randomUUID().toString());
                        return entityRepo.save(entity);
                    }
                });
    }

    @Override
    public Mono<Entity> setPosition(String id, Vector3 position) {
        return entityRepo.findById(id)
                .flatMap(entity -> {
                    entity.setPosition(position);
                    return entityRepo.save(entity);
                });
    }

    @Override
    public Mono<Entity> setRotation(String id, Quaternion rotation) {
        return entityRepo.findById(id)
                .flatMap(entity -> {
                    entity.setRotation(rotation);
                    return entityRepo.save(entity);
                });
    }

    @Override
    public Mono<Entity> setType(String id, String type) {
        return getById(id)
                .flatMap(entity -> {
                    entity.setType(type);
                    return entityRepo.save(entity);
                });
    }


    @Override
    public Mono<Entity> setEntityId(String id, String entityId) {
        return getById(id)
                .flatMap(entity -> {
                    entity.setEntityId(entityId);
                    return entityRepo.save(entity);
                });
    }

}
