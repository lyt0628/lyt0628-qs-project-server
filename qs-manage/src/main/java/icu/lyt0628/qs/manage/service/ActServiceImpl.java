package icu.lyt0628.qs.manage.service;

import icu.lyt0628.qs.model.entity.NoSuchEntityException;
import icu.lyt0628.qs.model.story.*;
import icu.lyt0628.qs.repo.ActRepo;
import icu.lyt0628.qs.repo.ChapterRepo;
import icu.lyt0628.qs.repo.EntityRepo;
import icu.lyt0628.qs.repo.EventRepo;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Map;
import java.util.UUID;


@Service
public class ActServiceImpl implements ActService {

    private final ActRepo actRepo;
    private final EntityRepo entityRepo;
    private final ChapterRepo chapterRepo;
    private final EventRepo eventRepo;
    private final ChapterService chapterService;

    public ActServiceImpl(ActRepo actRepo, EntityRepo entityRepo, ChapterRepo chapterRepo, EventRepo eventRepo, ChapterService chapterService) {
        this.actRepo = actRepo;
        this.entityRepo = entityRepo;
        this.chapterRepo = chapterRepo;
        this.eventRepo = eventRepo;
        this.chapterService = chapterService;
    }


    @Override
    public Mono<Act> getById(String actId) {
        return actRepo.findById(actId)
                .switchIfEmpty(Mono.error(new NoSuchActException(actId)));
    }

    @Override
    public Mono<Act> addSpawnEntity(String actId, String entityId) {
        return getById(actId)
                .flatMap(act -> entityRepo.existsById(entityId)
                        .flatMap(b->{ // 检查实体是否存在
                            if(!b){
                                throw new NoSuchEntityException(entityId);
                            }else {
                                // 实体不允许重复添加
                                if(!act.getSpawnEntities().contains(entityId)){
                                    act.getSpawnEntities().add(entityId);
                                }

                                return actRepo.save(act);
                            }
                        }));
    }

    @Override
    public Mono<Act> addSpawnEntities(String actId, String[] entityIds) {
        return getById(actId)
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
                            return actRepo.save(act);
                        }))
                        .then(Mono.just(act)));
    }

    @Override
    public Mono<Act> removeSpawnEntity(String actId, String entityId) {
        return getById(actId)
                .flatMap(act -> {
                    // 删除实体时候不必检查 实体是否存在
                    act.getSpawnEntities().remove(entityId);
                    return actRepo.save(act);
                });
    }

    @Override
    public Mono<Act> addDespawnEntity(String actId, String entityId) {
        return getById(actId)
                .flatMap(act -> entityRepo.existsById(entityId)
                        .flatMap(b->{ // 检查实体是否存在
                            if(!b){
                                throw new NoSuchEntityException(entityId);
                            }else {
                                if(!act.getDespawnEntities().contains(entityId)){
                                    act.getDespawnEntities().add(entityId);
                                }
                                return actRepo.save(act);
                            }
                        }));
    }

    @Override
    public Mono<Act> removeDespawnEntity(String actId, String entityId) {
        return getById(actId)
                .flatMap(act -> {
                    // 删除实体时候不必检查 实体是否存在
                    act.getDespawnEntities().remove(entityId);
                    return actRepo.save(act);
                });
    }

    @Override
    public Mono<Void> createChapterGraph(String actId) {
        return getById(actId)
                .flatMap(act-> createChapter().flatMap(chapter -> {
                    act.getChapterMap().put(UUID.randomUUID().toString(), chapter.getId());
                    return actRepo.save(act);
                })).then();
    }

    @Override
    public Mono<Void> removeChapterGraph(String actId, String graphId) {
        return getById(actId)
                .flatMap(act->{
                    String chapterId = act.getChapterMap().get(graphId);
                    return chapterService.getById(chapterId)
                            .flatMap(chapter -> {
                                if(!chapter.getAdjacentIds().isEmpty()){
                                    return Mono.error(new StoryInvalidOperationException(actId));
                                }
                                act.getChapterMap().remove(graphId);
                                return chapterRepo.delete(chapter)
                                        .then(actRepo.save(act));
                            });
                }).then();
    }

    /**
     * 创建空的章节，并为其创建空的事件作为根事件
     */
    private Mono<Chapter> createChapter(){
        return createChapter(new Chapter());
    }

    private Mono<Chapter> createChapter(Chapter chapter){
        return chapterRepo.save(chapter)
                .flatMap(saved -> eventRepo.save(new Event())
                        .flatMap(event -> {
                            saved.setRootEventId(event.getId());
                            return chapterRepo.save(saved);
                        }));
    }

    @Override
    public Mono<Void> createChapter(String preId) {
        return chapterService.getById(preId)
                .flatMap(pre->createChapter().flatMap(chapter -> {
                    pre.getAdjacentIds().add(chapter.getId());
                    return chapterRepo.save(pre);
                })).then();
    }

    @Override
    public Mono<Void> createChapterAsRoot(String actId, String graphId) {
        return getById(actId)
                .flatMap(act -> {
                    Map<String, String> chapterMap = act.getChapterMap();
                    if(!chapterMap.containsKey(graphId)){
                        return Mono.error(new NoSuchChapterGraphException(graphId));
                    }
                    String sucId = chapterMap.get(graphId);
                    return createChapter().flatMap(chapter->{
                        chapter.getAdjacentIds().add(sucId);
                        chapterMap.put(graphId, chapter.getId());

                        return actRepo.save(act);
                    });
                }).then();
    }

    @Override
    public Mono<Void> createChapterBetween(String actId, String preId, String sucId) {
        return Mono.zip(
                getById(actId).switchIfEmpty(Mono.error(new NoSuchActException(actId))),
                chapterRepo.findById(preId).switchIfEmpty(Mono.error(new NoSuchChapterException(preId))),
                chapterRepo.findById(sucId).switchIfEmpty(Mono.error(new NoSuchChapterException(sucId)))
        ).flatMap(tuple -> {
            Act act = tuple.getT1();
            Chapter preChapter = tuple.getT2();
            Chapter sucChapter = tuple.getT3();

            // 检查 preChapter 是否确实指向 sucChapter
            if (!preChapter.getAdjacentIds().contains(sucId)) {
                return Mono.error(new IllegalArgumentException("The specified chapters are not connected"));
            }

            // 创建新章节
            return createChapter().flatMap(newChapter -> {
                // 更新前驱章节的连接
                preChapter.getAdjacentIds().remove(sucId);
                preChapter.getAdjacentIds().add(newChapter.getId());

                // 设置新章节的连接
                newChapter.getAdjacentIds().add(sucId);

                // 保存所有更改
                return chapterRepo.save(preChapter)
                        .then(chapterRepo.save(newChapter))
                        .then(chapterRepo.save(sucChapter));
            });
        }).then();
    }


}
