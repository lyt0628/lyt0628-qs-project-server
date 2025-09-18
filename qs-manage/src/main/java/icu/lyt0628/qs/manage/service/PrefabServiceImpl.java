package icu.lyt0628.qs.manage.service;

import icu.lyt0628.qs.model.prefab.PrefabBehaviourType;
import icu.lyt0628.qs.model.prefab.*;
import icu.lyt0628.qs.repo.PrefabRepo;
import org.apache.logging.log4j.util.Strings;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@Service
public class PrefabServiceImpl implements PrefabService{
    private final PrefabRepo prefabRepo;

    public PrefabServiceImpl(PrefabRepo prefabRepo) {
        this.prefabRepo = prefabRepo;
    }

    @Override
    public Mono<Prefab> createPrefab(Prefab prefab) {
        String id = prefab.getId();
        if(Strings.isBlank(id)){
            throw new IllegalArgumentException("prefab id cannot be blank");
        }

        return prefabRepo.save(prefab);
    }

    @Override
    public Mono<Prefab> addComponent(String prefabId, BehaviourModel component) {
        if(Strings.isBlank(prefabId)){
            throw new IllegalArgumentException("prefab id cannot be blank");
        }

        return prefabRepo.findById(prefabId)
                .switchIfEmpty(Mono.error(new NoSuchPrefabException(prefabId)))
                .flatMap(prefab -> {
                    prefab.getComponents().add(component);
                    return prefabRepo.save(prefab);
                });
    }

//    @Override
//    public Mono<Prefab> setPrefabTransform(String prefabId, Transform transform) {
//        return prefabRepo.findById(prefabId)
//                .switchIfEmpty(Mono.error(new NoSuchPrefabException(prefabId)))
//                .flatMap(prefab -> {
//                    // 移除就的 Transform 组件
//                    prefab.getComponents().removeIf(c->c instanceof Transform);
//                    prefab.getComponents().add(transform);
//                    return prefabRepo.save(prefab);
//                });
//    }



    @Override
    public Flux<Prefab> getAllPrefab() {
        return prefabRepo.findAll();
    }

    @Override
    public Mono<Prefab> getPrefabById(String prefabId) {
        return prefabRepo.findById(prefabId)
                .switchIfEmpty(Mono.error(new NoSuchPrefabException(prefabId)));
    }

    @Override
    public Mono<Prefab> addKinematicCharacterController(String prefabId) {
        var type = PrefabBehaviourType.KINEMATIC_CHARACTER_CONTROLLER;
        return addSimpleComponentIfAbsent(prefabId, type);
    }

    @Override
    public Mono<Prefab> removeComponentsByType(String prefabId, PrefabBehaviourType type) {
        return getPrefabById(prefabId)
                .flatMap(prefab -> {
                    prefab.getComponents().removeIf(c->c.getType() == type);
                    return prefabRepo.save(prefab);
                });
    }

    private Mono<Prefab> addSimpleComponentIfAbsent(String prefabId, PrefabBehaviourType type) {
        return getPrefabById(prefabId)
                .flatMap(prefab -> {
                    List<BehaviourModel> components = prefab.getComponents();
                    if (components.stream().anyMatch(c -> c.getType() == type)) {
                        return Mono.just(prefab);
                    } else {
                        prefab.getComponents().add(new SimpleComponent(type));
                        return prefabRepo.save(prefab);
                    }
                });
    }

}
