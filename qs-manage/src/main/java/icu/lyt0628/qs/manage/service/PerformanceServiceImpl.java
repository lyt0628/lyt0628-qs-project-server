package icu.lyt0628.qs.manage.service;

import icu.lyt0628.qs.model.dialog.NoSuchDialogException;
import icu.lyt0628.qs.model.performance.*;
import icu.lyt0628.qs.repo.DialogRepo;
import icu.lyt0628.qs.repo.PerformanceRepo;
import org.apache.commons.collections4.ListUtils;
import org.apache.commons.lang3.NotImplementedException;
import org.apache.logging.log4j.util.Strings;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Objects;

@Service
public class PerformanceServiceImpl implements PerformanceService{
    private final PerformanceRepo performanceRepo;
    private final DialogRepo dialogRepo;

    public PerformanceServiceImpl(PerformanceRepo performanceRepo, DialogRepo dialogRepo) {
        this.performanceRepo = performanceRepo;
        this.dialogRepo = dialogRepo;
    }

    @Override
    public Mono<Performance> createPerformance(PerformanceType type) {
        Performance performance = createEmptyPerformance(type);
        if(performance == null){
            return Mono.error(new NotImplementedException());
        }

        return performanceRepo.save(performance);
    }

    @Override
    public Mono<Performance> createPerformanceFlat(String parentId, PerformanceType type) {
        return getPerformanceById(parentId)
                .flatMap(parent->{
                    // 构建 表演
                    Performance performance = createEmptyPerformance(type);
                    if(performance == null){
                        return Mono.error(new NotImplementedException());
                    }

                    performance.setParentId(parent.getId());
                    return performanceRepo.save(performance);
                });
    }

    @Override
    public Mono<Performance> getPerformanceById(String parentId) {
        return performanceRepo.findById(parentId)
                .switchIfEmpty(Mono.error(new NoSuchPerformanceException(parentId)));
    }


    // TODO, 验证表演数据
    @Override
    public Flux<Performance> createPerformanceFlat(Performance perf) {
        // 确保id 从新由数据库生成
        perf.setId(null);
        ///  表演数据验证器验证数据
        return performanceRepo.save(perf)
                .expand(saved->Flux.fromIterable(saved.getChildren())
                        .flatMap(performanceRepo::save));
    }

    @Override
    public Mono<Performance> createPerformance(Performance perf) {
        // TODO 验证表演数据， 表演树太大了 必须从完整模型中构建
        perf.setId(null); // TODO 对于子文档赋予uuid
        return performanceRepo.save(perf);
    }

    @Override
    public Mono<DialogPerformance> setDialog(String perfId, String dialogId) {
        return getPerformanceById(perfId)
                .flatMap(perf->{
                    if(perf.getType() != PerformanceType.DIALOG){
                        return Mono.error(new PerformanceTypeMismatchException("expect PerformanceType.DIALOG, but "+ perf.getType()));
                    }
                    DialogPerformance performance = (DialogPerformance) perf;
                    // TODO Dialog 的 id 修改为 String 类型
                    return dialogRepo.existsByRid(dialogId)
                            .flatMap(b->{
                                if(!b){
                                    return Mono.error(new NoSuchDialogException(dialogId.toString()));
                                }

                                performance.setDialogId(dialogId);
                                return performanceRepo.save(performance);
                            });
                });
    }

    @Override
    public Mono<QueueAnimationClipPerformance> setAnimationClip(String perfId, String clip) {
        return getPerformanceById(perfId)
                .flatMap(perf->{
                    if(perf.getType() != PerformanceType.QUEUE_ANIMATION_CLIP){
                        return Mono.error(new PerformanceTypeMismatchException("expect PerformanceType.QUEUE_ANIMATION_CLIP, but " + perf.getType()));
                    }

                    QueueAnimationClipPerformance performance = (QueueAnimationClipPerformance) perf;
                    performance.setClip(clip);
                    return performanceRepo.save(performance);
                });
    }

    @Override
    public Mono<QueueAnimationClipPerformance> addClipAnimationTransition(String perfId, AnimationTransition transition) {
        return getPerformanceById(perfId)
                .flatMap(perf -> {
                    if(perf.getType() != PerformanceType.QUEUE_ANIMATION_CLIP){
                        throw new PerformanceTypeMismatchException("expect PerformanceType.QUEUE_ANIMATION_CLIP, but " + perf.getType());
                    }
                    // TODO 验证目标表演存在
                    QueueAnimationClipPerformance clipPerformance = (QueueAnimationClipPerformance) perf;


                    var transitions = ListUtils.select(clipPerformance.getTransitions(), p-> Objects.equals(p.getTarget(), transition.getTarget()));
                    transitions.add(transition);
                    clipPerformance.setTransitions(transitions);

                    return performanceRepo.save(clipPerformance);
                });
    }

    @Override
    public Mono<QueueAnimationClipPerformance> removeClipAnimationTransition(String perfId, String targetId) {
        return null;
    }

    @Override
    public Mono<InstantiationPerformance> setInstantiationPrefab(String perfId, String prefab) {
        return getPerformanceById(perfId)
                .flatMap(perf->{
                    if(perf.getType() != PerformanceType.INSTANTIATION){
                        return Mono.error(new PerformanceTypeMismatchException("expect PerformanceType.VFX, but " + perf.getType()));
                    }
                    InstantiationPerformance performance = (InstantiationPerformance) perf;
                    performance.setPrefab(prefab);

                    return performanceRepo.save(performance);
                });
    }

    @Override
    public Mono<UnityTimelinePerformance> setTimelineAsset(String perfId, String timelineAsset) {
        return getPerformanceById(perfId)
                .flatMap(perf->{
                    if(perf.getType() != PerformanceType.UNITY_TIMELINE){
                        return Mono.error(new PerformanceTypeMismatchException("expect PerformanceType.UNITY_TIMELINE, but " + perf.getType()));
                    }
                    UnityTimelinePerformance performance = (UnityTimelinePerformance) perf;
                    performance.setTimeline(timelineAsset);

                    return performanceRepo.save(performance);
                });
    }

    @Override
    public Mono<Performance> editPerformance(Performance performance) {
        if(Strings.isBlank(performance.getId())){
            return Mono.error(new IllegalArgumentException("performance id cannot be blank"));
        }
        // TODO 验证表演数据

        return performanceRepo.existsById(performance.getId())
                .flatMap(b->{
                    if(!b){
                        return Mono.error(new NoSuchPerformanceException(performance.getId()));
                    }

                    return performanceRepo.save(performance);
                });
    }



    /**
     * 创建新的表演对象， null 表示表演类型不支持
     */
    private static Performance createEmptyPerformance(PerformanceType type){
        return switch (type) {
            case DIALOG ->  new DialogPerformance();
            case STANDALONE_HUD -> new HudPerformance();
            case UNITY_TIMELINE -> new UnityTimelinePerformance();
            case QUEUE_ANIMATION_CLIP -> new QueueAnimationClipPerformance();
            case INSTANTIATION -> new InstantiationPerformance();
            case CINEMACHINE -> new CinemachinePerformance();
            case TEXT -> new TextPerformance();
            case ENTITY_ANIMATION_CLIP -> new EntityAnimationClipPerformance();
            case null, default -> null;
        };
    }
}
