package icu.lyt0628.qs.manage.service;

import icu.lyt0628.qs.model.entity.NoSuchEntityException;
import icu.lyt0628.qs.model.performance.NoSuchPerformanceException;
import icu.lyt0628.qs.model.story.*;
import icu.lyt0628.qs.repo.EntityRepo;
import icu.lyt0628.qs.repo.PerformanceRepo;
import icu.lyt0628.qs.repo.StoryPointRepo;
import org.apache.commons.lang3.NotImplementedException;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Objects;

@Service
public class StoryPointServiceImpl implements StoryPointService {
    private final StoryPointRepo storyPointRepo;
    private final EntityRepo entityRepo;
    private final PerformanceRepo performanceRepo;

    public StoryPointServiceImpl(StoryPointRepo storyPointRepo, EntityRepo entityRepo, PerformanceRepo performanceRepo) {
        this.storyPointRepo = storyPointRepo;
        this.entityRepo = entityRepo;
        this.performanceRepo = performanceRepo;
    }


    @Override
    public Mono<StoryPoint> getById(String storyPointId){
        return storyPointRepo.findById(storyPointId)
                .switchIfEmpty(Mono.error(new NoSuchStoryPointException(storyPointId)));
    }


    @Override
    public Mono<StoryPoint> changeStoryPointType(String storyPointId, StoryPointType type) {
        return getById(storyPointId)
                .flatMap(old -> {
                    if(old.getType() == type){
                        return Mono.empty();
                    }

                    StoryPoint storyPoint;
                    if(type == StoryPointType.PERFORMANCE){
                        storyPoint = new PerformanceStoryPoint();
                    }else {
                        return Mono.error(new NotImplementedException());
                    }


                    // 拷贝旧故事点数据
                    storyPoint.setId(old.getId());
                    storyPoint.setAdjacentIds(old.getAdjacentIds());
                    storyPoint.setSpawnEntities(old.getSpawnEntities());
                    storyPoint.setDespawnEntities(old.getDespawnEntities());
                    return storyPointRepo.save(storyPoint);
                });
    }

    @Override
    public Mono<StoryPoint> addSpawnEntity(String storyPointId, String entityId) {
        return getById(storyPointId)
                .flatMap(storyPoint -> entityRepo.existsById(entityId)
                        .flatMap(b->{ // 检查实体是否存在
                            if(!b){
                                return Mono.error(new NoSuchEntityException(entityId));
                            }else {
                                // 实体不允许重复添加
                                if(!storyPoint.getSpawnEntities().contains(entityId)){
                                    storyPoint.getSpawnEntities().add(entityId);
                                }

                                return storyPointRepo.save(storyPoint);
                            }
                        }));
    }

    @Override
    public Mono<StoryPoint> addSpawnEntities(String storyPointId, String[] entityIds) {
        return getById(storyPointId)
                .flatMap(storyPoint -> Flux.just(entityIds)
                        .doOnNext(entityId-> entityRepo.existsById(entityId)
                                .map(b->{ // 检查实体是否存在
                                    if(!b){
                                        throw new NoSuchEntityException(entityId);
                                    }else {
                                        return entityId;
                                    }
                                }))
                        .then(Mono.defer(()->{
                            for (String entityId : entityIds) {
                                // 检查重复
                                if(!storyPoint.getSpawnEntities().contains(entityId)){
                                    storyPoint.getSpawnEntities().add(entityId);
                                }
                            }
                            return storyPointRepo.save(storyPoint);
                        }))
                        .then(Mono.just(storyPoint)));
    }

    @Override
    public Mono<StoryPoint> removeSpawnEntity(String actId, String entityId) {
        return getById(actId)
                .flatMap(act -> {
                    // 删除实体时候不必检查 实体是否存在
                    act.getSpawnEntities().remove(entityId);
                    return storyPointRepo.save(act);
                });
    }

    @Override
    public Mono<StoryPoint> addDespawnEntity(String storyPointId, String entityId) {
        return getById(storyPointId)
                .flatMap(storyPoint -> entityRepo.existsById(entityId)
                        .flatMap(b->{ // 检查实体是否存在
                            if(!b){
                                return Mono.error(new NoSuchEntityException(entityId));
                            }else {
                                // 实体不允许重复添加
                                if(!storyPoint.getDespawnEntities().contains(entityId)){
                                    storyPoint.getDespawnEntities().add(entityId);
                                }

                                return storyPointRepo.save(storyPoint);
                            }
                        }));
    }

    @Override
    public Mono<StoryPoint> removeDespawnEntity(String actId, String entityId) {
        return getById(actId)
                .flatMap(act -> {
                    // 删除实体时候不必检查 实体是否存在
                    act.getDespawnEntities().remove(entityId);
                    return storyPointRepo.save(act);
                });
    }

    // 设置 表演故事点的表演， 表演是属于外部类型数据，这边只是表示一个引用
    // 数据脏了也没办法，必须我们手动维护
    @Override
    public Mono<PerformanceStoryPoint> setPerformance(String storyPointId, String performanceId) {
        return performanceRepo.existsById(performanceId)
                .flatMap(b->{
                    if(!b){
                        return Mono.error(new NoSuchPerformanceException(performanceId));
                    }

                    return getById(storyPointId)
                            .flatMap(storyPoint -> {
                                if(storyPoint.getType() != StoryPointType.PERFORMANCE){
                                    return Mono.error(new StoryPointTypeMismatchException("expect StoryPointType.PERFORMANCE, but" + storyPoint.getType()));
                                }

                                // 表演和故事点都合适，就更新数据
                                PerformanceStoryPoint performanceStoryPoint = (PerformanceStoryPoint) storyPoint;

                                // 没有变动，无需更新
                                if(Objects.equals(performanceStoryPoint.getPerfId(), performanceId)){
                                    return Mono.just(performanceStoryPoint);
                                }

                                performanceStoryPoint.setPerfId(performanceId);
                                return storyPointRepo.save(performanceStoryPoint);
                            });
                });
    }


}
