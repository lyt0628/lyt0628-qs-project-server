package top.kzre.neframework.resource;

import reactor.core.publisher.Mono;

/**
 * 资源提供者，负责从文件提供中获取资源
 */
public interface ResourceProvider {
    /**
     * 资源提供者的id
     */
    String getId();

    <T> Mono<T> provide(ResourceLocation location);

}