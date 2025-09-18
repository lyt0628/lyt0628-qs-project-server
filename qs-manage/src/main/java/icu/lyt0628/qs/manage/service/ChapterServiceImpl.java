package icu.lyt0628.qs.manage.service;

import icu.lyt0628.qs.model.entity.NoSuchEntityException;
import icu.lyt0628.qs.model.story.*;
import icu.lyt0628.qs.repo.ChapterRepo;
import icu.lyt0628.qs.repo.EntityRepo;
import icu.lyt0628.qs.repo.EventRepo;
import org.apache.commons.lang3.NotImplementedException;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ChapterServiceImpl implements ChapterService {
    private final ChapterRepo chapterRepo;
    private final EventRepo eventRepo;
    private final EntityRepo entityRepo;

    public ChapterServiceImpl(ChapterRepo chapterRepo, EventRepo eventRepo, EntityRepo entityRepo, EventService eventService) {
        this.chapterRepo = chapterRepo;
        this.eventRepo = eventRepo;
        this.entityRepo = entityRepo;
    }

    @Override
    public Mono<Chapter> getById(String chapterId) {
        return chapterRepo.findById(chapterId)
                .switchIfEmpty(Mono.error(new NoSuchChapterException(chapterId)));
    }

    @Override
    public Mono<Void> createEventAsRoot(String chapterId) {
        return getById(chapterId)
                .flatMap(chapter -> {
                    Event event = new Event();

                    // 无根表演
                    if(StringUtils.isBlank(chapter.getRootEventId())){
                        return eventRepo.save(event)
                                .flatMap(saved->{
                                    chapter.setRootEventId(saved.getId());
                                    return chapterRepo.save(chapter);
                                });
                    }else {
                        // 有根表演
                        event.getAdjacentIds().add(chapter.getRootEventId());
                        return eventRepo.save(event)
                                .flatMap(sp->{
                                    chapter.setRootEventId(sp.getId());
                                    return chapterRepo.save(chapter);
                                });
                    }
                }).then();
    }

    @Override
    public Mono<Chapter> addSpawnEntity(String chapterId, String entityId) {
        return getById(chapterId)
                .flatMap(chapter -> entityRepo.existsById(entityId)
                        .flatMap(b->{ // 检查实体是否存在
                            if(!b){
                                throw new NoSuchEntityException(entityId);
                            }else {
                                // 实体不允许重复添加
                                if(!chapter.getSpawnEntities().contains(entityId)){
                                    chapter.getSpawnEntities().add(entityId);
                                }

                                return chapterRepo.save(chapter);
                            }
                        }));
    }

    @Override
    public Mono<Chapter> addSpawnEntities(String actId, String[] entityId) {
        return null;
    }

    @Override
    public Mono<Chapter> removeSpawnEntity(String chapterId, String entityId) {
        return getById(chapterId)
                .flatMap(act -> {
                    // 删除实体时候不必检查 实体是否存在
                    act.getSpawnEntities().remove(entityId);
                    return chapterRepo.save(act);
                });
    }

    @Override
    public Mono<Chapter> addDespawnEntity(String chapterId, String entityId) {
        return getById(chapterId)
                .flatMap(chapter -> entityRepo.existsById(entityId)
                        .flatMap(b->{ // 检查实体是否存在
                            if(!b){
                                throw new NoSuchEntityException(entityId);
                            }else {
                                // 实体不允许重复添加
                                if(!chapter.getDespawnEntities().contains(entityId)){
                                    chapter.getDespawnEntities().add(entityId);
                                }

                                return chapterRepo.save(chapter);
                            }
                        }));
    }

    @Override
    public Mono<Chapter> removeDespawnEntity(String actId, String entityId) {
        return null;
    }



    @Override
    public Mono<Void> createEvent(String preId) {
        return eventRepo.findById(preId)
                .switchIfEmpty(Mono.error(new NoSuchEventException(preId)))
                .flatMap(prev -> {
                    Event event = new Event();
                    // 创建新event
                    return eventRepo.save(event)
                            // 设置 邻接表
                            .flatMap(savedEvent->{
                                prev.getAdjacentIds().add(savedEvent.getId());
                                return eventRepo.save(prev)
                                        .then(Mono.just(savedEvent));
                            });
                }).then();
    }

    @Override
    public Mono<Void> createEventBetween(String chapterId, String preId, String sucId) {
        return Mono.zip(
                getById(chapterId).switchIfEmpty(Mono.error(new NoSuchChapterException(chapterId))),
                eventRepo.findById(preId).switchIfEmpty(Mono.error(new NoSuchEventException(preId))),
                eventRepo.findById(sucId).switchIfEmpty(Mono.error(new NoSuchEventException(sucId)))
        ).flatMap(tuple -> {
            Chapter chapter = tuple.getT1();
            Event preEvent = tuple.getT2();
            Event sucEvent = tuple.getT3();

            // 检查前驱事件是否确实指向后继事件
            if (!preEvent.getAdjacentIds().contains(sucId)) {
                return Mono.error(new IllegalArgumentException("The specified events are not connected"));
            }

            // 创建新事件
            Event newEvent = new Event();
            newEvent.getAdjacentIds().add(sucId);

            // 保存新事件
            return eventRepo.save(newEvent)
                    .flatMap(savedEvent -> {
                        // 更新前驱事件的连接
                        preEvent.getAdjacentIds().remove(sucId);
                        preEvent.getAdjacentIds().add(savedEvent.getId());

                        // 检查后继事件是否是根事件
                        if (sucId.equals(chapter.getRootEventId())) {
                            // 如果后继事件是根事件，将新事件设为根事件
                            chapter.setRootEventId(savedEvent.getId());
                            return chapterRepo.save(chapter)
                                    .then(eventRepo.save(preEvent));
                        } else {
                            // 否则只需保存前驱事件
                            return eventRepo.save(preEvent);
                        }
                    });
        }).then();
    }

    @Override
    public Mono<Void> removeEvent(String chapterId, String eventId) {
        return Mono.zip(
                getById(chapterId).switchIfEmpty(Mono.error(new NoSuchChapterException(chapterId))),
                eventRepo.findById(eventId).switchIfEmpty(Mono.error(new NoSuchEventException(eventId)))
        ).flatMap(tuple -> {
            Chapter chapter = tuple.getT1();
            Event eventToRemove = tuple.getT2();

            // 检查事件是否是根事件
            boolean isRootEvent = eventId.equals(chapter.getRootEventId());

            // 获取后继节点
            List<String> successors = eventToRemove.getAdjacentIds();

            // 查找前驱节点（指向当前事件的事件）
            return eventRepo.findAllByAdjacentIdsContaining(eventId)
                    .collectList()
                    .flatMap(predecessors -> {
                        if (!predecessors.isEmpty()) {
                            // 情况1：有前驱节点，将所有后继节点连接到每个前驱节点
                            List<Mono<Event>> updatePredecessors = predecessors.stream()
                                    .map(pred -> {
                                        pred.getAdjacentIds().remove(eventId);
                                        pred.getAdjacentIds().addAll(successors);
                                        return eventRepo.save(pred);
                                    })
                                    .collect(Collectors.toList());

                            return Mono.when(updatePredecessors)
                                    .then(eventRepo.deleteById(eventId));
                        } else if (isRootEvent) {
                            // 情况2和3：删除的是根节点
                            if (successors.size() == 1) {
                                // 情况2：只有一个后继节点，将其设为新的根节点
                                String newRoot = successors.getFirst();
                                chapter.setRootEventId(newRoot);
                                return chapterRepo.save(chapter)
                                        .then(eventRepo.deleteById(eventId));
                            } else if (successors.isEmpty()) {
                                // 情况3：没有后继节点，直接删除目标事件
                                return eventRepo.deleteById(eventId);
                            } else {
                                // 特殊情况：有多个后继节点，不允许删除
                                return Mono.error(new IllegalStateException("Cannot remove root event with multiple successors"));
                            }
                        } else {
                            // 事件没有前驱也不是根节点，可能是孤立节点，直接删除
                            return eventRepo.deleteById(eventId);
                        }
                    });
        }).then();
    }
}
