package icu.lyt0628.qs.manage.service;

import icu.lyt0628.qs.model.entity.NoSuchEntityException;
import icu.lyt0628.qs.model.math.Vector3;
import icu.lyt0628.qs.model.story.*;
import icu.lyt0628.qs.repo.EntityRepo;
import icu.lyt0628.qs.repo.EventRepo;
import icu.lyt0628.qs.repo.StoryPointRepo;
import org.apache.commons.lang3.NotImplementedException;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class EventServiceImpl implements EventService {
    private final EventRepo eventRepo;
    private final StoryPointRepo storyPointRepo;
    private final EntityRepo entityRepo;
    public EventServiceImpl(EventRepo eventRepo, StoryPointRepo storyPointRepo, EntityRepo entityRepo) {
        this.eventRepo = eventRepo;
        this.storyPointRepo = storyPointRepo;
        this.entityRepo = entityRepo;
    }

    public Mono<Event> getById(String eventId){
        return eventRepo.findById(eventId)
                .switchIfEmpty(Mono.error(new NoSuchEventException(eventId)));
    }


    @Override
    public Mono<Event> addSpawnEntity(String eventId, String entityId) {
        return getById(eventId)
                .flatMap(event -> entityRepo.existsById(entityId)
                        .flatMap(b->{ // 检查实体是否存在
                            if(!b){
                                throw new NoSuchEntityException(entityId);
                            }else {
                                // 实体不允许重复添加
                                if(!event.getSpawnEntities().contains(entityId)){
                                    event.getSpawnEntities().add(entityId);
                                }

                                return eventRepo.save(event);
                            }
                        }));
    }

    @Override
    public Mono<Event> addSpawnEntities(String eventId, String[] entityIds) {
        return getById(eventId)
                .flatMap(act -> Flux.just(entityIds)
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
                                if(!act.getSpawnEntities().contains(entityId)){
                                    act.getSpawnEntities().add(entityId);
                                }
                            }
                            return eventRepo.save(act);
                        }))
                        .then(Mono.just(act)));
    }

    @Override
    public Mono<Event> removeSpawnEntity(String eventId, String entityId) {
        return getById(eventId)
                .flatMap(act -> {
                    // 删除实体时候不必检查 实体是否存在
                    act.getSpawnEntities().remove(entityId);
                    return eventRepo.save(act);
                });
    }

    @Override
    public Mono<Event> addDespawnEntity(String eventId, String entityId) {
        return getById(eventId)
                .flatMap(act -> entityRepo.existsById(entityId)
                        .flatMap(b->{ // 检查实体是否存在
                            if(!b){
                                throw new NoSuchEntityException(entityId);
                            }else {
                                if(!act.getDespawnEntities().contains(entityId)){
                                    act.getDespawnEntities().add(entityId);
                                }
                                return eventRepo.save(act);
                            }
                        }));
    }

    @Override
    public Mono<Event> removeDespawnEntity(String eventId, String entityId) {
        return getById(eventId)
                .flatMap(act -> {
                    // 删除实体时候不必检查 实体是否存在
                    act.getDespawnEntities().remove(entityId);
                    return eventRepo.save(act);
                });
    }

    @Override
    public Mono<Void> createStoryPointAsRoot(String eventId, StoryPointType type) {
        return getById(eventId)
                .flatMap(event -> {

                    StoryPoint storyPoint;
                    switch (type) {
                        case PERFORMANCE -> storyPoint = new PerformanceStoryPoint();
                        case UNTIL_POSITION -> storyPoint = new UntilPositionStoryPoint();
                        case null, default -> {
                            return Mono.error(new NotImplementedException());
                        }
                    }

                    // 无根表演
                    if(StringUtils.isBlank(event.getRootPointId())){
                        return storyPointRepo.save(storyPoint)
                                .flatMap(sp->{
                                    event.setRootPointId(sp.getId());
                                    return eventRepo.save(event);
                                });
                    }else {
                        // 有根表演
                        storyPoint.getAdjacentIds().add(event.getRootPointId());
                        return storyPointRepo.save(storyPoint)
                                .flatMap(sp->{
                                    event.setRootPointId(sp.getId());
                                    return eventRepo.save(event);
                                });
                    }
                }).then();
    }



    @Override
    public Mono<Void> createStoryPoint(String preId, StoryPointType type) {
        // 先检查前驱节点
        return storyPointRepo.findById(preId)
                .switchIfEmpty(Mono.error(new NoSuchStoryPointException(preId)))
                .flatMap(prev-> {
                    // 构建空表演
                    StoryPoint storyPoint = createEmptyStoryPoint(type);
                    if(storyPoint == null){
                        return Mono.error(new NotImplementedException());
                    }

                    return storyPointRepo.save(storyPoint)
                            .flatMap(savedStoryPoint->{
                                prev.getAdjacentIds().add(savedStoryPoint.getId());
                                return storyPointRepo.save(prev);
                            });
                }).then();
    }

    private static StoryPoint createEmptyStoryPoint(StoryPointType type) {

        switch (type) {
            case PERFORMANCE -> {
                return new PerformanceStoryPoint();
            }
            case UNTIL_POSITION -> {
                var storyPoint = new UntilPositionStoryPoint();
                storyPoint.setPos(new Vector3(0, 0, 0));
                storyPoint.setDistance(3f);
                return storyPoint;
            }
            case null, default -> {
                return null;
            }
        }
    }

    @Override
    public Mono<Void> createStoryPointBetween(String preId, String sucId, StoryPointType type) {
        return Mono.zip(
                storyPointRepo.findById(preId).switchIfEmpty(Mono.error(new NoSuchStoryPointException(preId))),
                storyPointRepo.findById(sucId).switchIfEmpty(Mono.error(new NoSuchStoryPointException(sucId)))
        ).flatMap(tuple -> {
            StoryPoint preStoryPoint = tuple.getT1();
            StoryPoint sucStoryPoint = tuple.getT2();

            // 检查 preStoryPoint 是否确实指向 sucStoryPoint
            if (!preStoryPoint.getAdjacentIds().contains(sucId)) {
                return Mono.error(new IllegalArgumentException("The specified story points are not connected"));
            }

            // 根据类型创建新的故事点
            StoryPoint newStoryPoint;
            switch (type) {
                case PERFORMANCE:
                    newStoryPoint = new PerformanceStoryPoint();
                    break;
                default:
                    return Mono.error(new NotImplementedException("Story point type not implemented: " + type));
            }

            // 保存新故事点
            return storyPointRepo.save(newStoryPoint)
                    .flatMap(savedStoryPoint -> {
                        // 更新前驱故事点的连接
                        preStoryPoint.getAdjacentIds().remove(sucId);
                        preStoryPoint.getAdjacentIds().add(savedStoryPoint.getId());

                        // 设置新故事点的连接
                        savedStoryPoint.getAdjacentIds().add(sucId);

                        // 保存所有更改
                        return storyPointRepo.save(preStoryPoint)
                                .then(storyPointRepo.save(savedStoryPoint))
                                .then(storyPointRepo.save(sucStoryPoint));
                    });
        }).then();
    }

    @Override
    public Mono<Void> removeStoryPoint(String storyPointId) {
        return storyPointRepo.findById(storyPointId)
                .flatMap(storyPoint -> {
                    // 不允许删除含有邻接节点的故事点
                    var adjs = storyPoint.getAdjacentIds();
                    if(!adjs.isEmpty()){

                        return Mono.error(new StoryInvalidOperationException(storyPointId));
                    }
                    // 如果是根故事点，就移除事件对该故事点的引用
                    return eventRepo.findByRootPointId(storyPointId)
                            .flatMap(event -> {
                                event.setRootPointId(null);
                                return eventRepo.save(event);
                            });
                }).then();
    }




}
