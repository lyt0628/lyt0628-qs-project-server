package icu.lyt0628.qs.manage.service;

import icu.lyt0628.qs.model.performance.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * 提供 Performance 的泛型处理
 * 我们有两种编辑模式，一种是先创建空对象，再编辑
 * 二是从外部直接获取 完整数据对象
 */
public interface PerformanceService {
    Mono<Performance> getPerformanceById(String perfId);

    /**
     * 构建一个表演，无父节点，也就是一个新的表演树
     */
    Mono<Performance> createPerformance(PerformanceType type);

    /**
     * 创建一个新的表演，指定其父节点
     */
    Mono<Performance> createPerformanceFlat(String parentId, PerformanceType type);

    /**
     * 递归的创建整个表演树, 表演树层级扁平化存储
     * <p>
     * 表演一般是从 unity 直接导出，所以 外部直接提供对应节点,要求外部表演是完整的
     * id 会由内部重新生成
     */
    Flux<Performance> createPerformanceFlat(Performance perf);

    /**
     * 创建表演，存储为单一文档，默认都应该这么存，除非表演节点需要共用。
     * 专门处理扁平节点的 api 在结尾加上 flat
     */
    Mono<Performance> createPerformance(Performance perf);


    /**
     * 编辑表演数据，为表单修改提供的 api
     */
    Mono<Performance> editPerformance(Performance performance);

    /// 对具体表演数据进行编辑

    /**
     * 设置对话表演的对话
     */
    Mono<DialogPerformance> setDialog(String perfId, String dialogId);

    /**
     * 设置 动画片段表演的对应资源路径
     * 操作越细，出错概率越低，优先调用细操作api， 而不是完整更新 api
     */
    Mono<QueueAnimationClipPerformance> setAnimationClip(String perfId, String clip);

    /**
     * 为 clip 表演添加一个目标过度
     */
    Mono<QueueAnimationClipPerformance> addClipAnimationTransition(String perfId, AnimationTransition transition);

    /**
     * 删除 到达目标表演的过度
     */
    Mono<QueueAnimationClipPerformance> removeClipAnimationTransition(String perfId, String targetId);

    /**
     * 设置 实体生成表演的目标生成 预制体
     */
    Mono<InstantiationPerformance> setInstantiationPrefab(String perfId, String prefab);
    Mono<UnityTimelinePerformance> setTimelineAsset(String perfId, String timelineAsset);


    // TODO 创建实例的 Facade 方法
}
