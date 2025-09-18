package icu.lyt0628.qs.core.resource_manager;

import icu.lyt0628.qs.model.resourcemanager.ResourceLocation;
import reactor.core.publisher.Mono;

/**
 * 资源提供者，表示一个储存资源的平台，根据
 */
public interface ResourceProvider {
    /**
     * 资源提供者的id
     */
    String getId();

    /**
     * 如果使用非响应式就是一大堆的回调，响应式的话就是打直球了.
     * 提供资源，如果无法获取到这个资源，就返回 空流
     */
    <T> Mono<T> provide(Class<T> type, ResourceLocation location);
}
