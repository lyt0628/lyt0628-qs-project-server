package icu.lyt0628.qs.core.resource_manager;

import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * TODO: 资源抽象层
 * 整个程序的不同连接都是共用的一份资源.因此可能在不同线程中访问.
 * 资源一共可能存在哪些地方。
 * 这个构件的作用是屏蔽这些差距。
 * 现在引用的唯一依据是 资源id.
 * 那么肯定要有一个数据结构
 * {
 *     id，
 *     储存类型，
 *     目标资源引用，
 *     目标资源加载器，
 * }
 * 1. classpath
 * 2. 文件系统
 * 3. oss 等 vfs
 * 4. 数据库重建
 *
 * 之后再来做这个了，时间不够。先把周边系统完成
 * locator 和 provider 需要放到外部进行配置。
 * 因为有依赖，还是不要使用单例子好
 */
@Component
public final class ResourceManagerImpl implements ResourceManager{
    private final List<ResourceLocator> resourceLocators = new ArrayList<>();
    private final List<ResourceProvider> resourceProviders = new ArrayList<>();

    public void addResourceLocator(MongoDBResourceLocator mongoDBResourceLocator, LocalFileSystemResourceProvider localFileSystemResourceProvider){
        resourceLocators.add(mongoDBResourceLocator);
        resourceProviders.add(localFileSystemResourceProvider);
    }

    public void addResourceProvider(ResourceProvider provider){
        resourceProviders.add(provider);
    }

    public <T> Mono<T> load(String key, Class<T> type){
        return Flux.fromIterable(resourceLocators)
                // 找出location
                .flatMap(locator-> locator.locate(key,type))
                // 提供资源
                .flatMap(location-> Flux.fromIterable(resourceProviders)
                        // 过滤提供者
                        .filter(provider-> Objects.equals(provider.getId(), location.getProviderId()))
                        .flatMap(provider-> provider.provide(type, location)))
                // 拿到第一个获取到的资源，如果获取不到资源就返回 empty，由于懒加载的，所以资源不会开销不会太大
                .next().switchIfEmpty(Mono.error(new InvalidResourceKeyException(key)));
    }
}