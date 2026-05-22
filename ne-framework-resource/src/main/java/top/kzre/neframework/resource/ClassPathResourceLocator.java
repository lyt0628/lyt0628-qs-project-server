package top.kzre.neframework.resource;

import reactor.core.publisher.Mono;

/**
 * 将所有资源 key 直接映射到 classpath 提供者的定位器。
 */
public class ClassPathResourceLocator implements ResourceLocator {

    private static final String ID = "classpath";

    @Override
    public String getId() {
        return ID;
    }

    @Override
    public Mono<ResourceLocation> locate(String key, Class<?> type) {
        // 构造完整的 ResourceLocation
        ResourceLocation location = new ResourceLocation();
        location.setId(key);               // 资源唯一标识，就用 key 本身
        location.setKey(key);              // 原始查询 key
        location.setProviderId(ID);        // 指定由 classpath 提供者加载
        location.setInternalId(key);       // classpath 下的实际路径（与 key 相同）
        location.setType(type.getName());
        return Mono.just(location);
    }
}