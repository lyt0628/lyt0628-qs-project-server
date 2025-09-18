package icu.lyt0628.qs.core.resource_manager;

import icu.lyt0628.qs.model.resourcemanager.ResourceLocation;
import reactor.core.publisher.Mono;

/**
 * 根据给定id定位资源位置。
 */
public interface ResourceLocator {
    /**
     * 资源定位器的id
     */
    String getId();

    /**
     * 定位资源路径，如果定位到资源位置，就把资源的位置加进集合中.
     * 如果定位到资源就返回地址，否则返回为空流
     */
    Mono<ResourceLocation> locate(String key, Class<?> type);

}
