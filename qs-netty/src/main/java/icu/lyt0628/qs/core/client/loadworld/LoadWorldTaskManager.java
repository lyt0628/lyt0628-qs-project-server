package icu.lyt0628.qs.core.client.loadworld;

import reactor.core.publisher.Mono;

/**
 * 管理进入世界所需要的初始化任务
 */
public interface LoadWorldTaskManager {
    /**
     * 重置任务加载状态，可能因为玩家从大世界登出
     */

    Mono<Void> initializeWorld();
    void registerTask(LoadWorldTask task);
    void unregisterTask(LoadWorldTask task);
}