package icu.lyt0628.qs.client.loadworld;

import reactor.core.publisher.Mono;

/**
 * 加载大世界的一个任务项
 *
 */
public interface LoadWorldTask {
    Mono<LoadWorldTaskResult> onEnterWorld();

}
