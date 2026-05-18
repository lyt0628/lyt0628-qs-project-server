package icu.lyt0628.qs.core.resource;

import org.apache.commons.io.FilenameUtils;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 整个程序的不同连接都是共用的一份资源.因此可能在不同线程中访问.
 */
@Component
public final class ResourceManager {
    private static final List<ResourceLocator> resourceLocators = new ArrayList<>();
    private static final List<ResourceProvider> resourceProviders = new ArrayList<>();

    public static void addResourceProvider(ResourceProvider provider){
        resourceProviders.add(provider);
    }

    public static void addResourceLocator(ResourceLocator locator){
        resourceLocators.add(locator);
    }


    public static <T> Mono<T> load(String key, Class<T> type){
        return Flux.fromIterable(resourceLocators)
                // 找出location
                .flatMap(locator-> locator.locate(key,type))
                .switchIfEmpty(Mono.error(new Exception("No locator")))
                // 提供资源
                .flatMap(location-> Flux.fromIterable(resourceProviders)
                        // 过滤提供者
                        .filter(provider-> Objects.equals(provider.getId(), location.getProviderId()))
                        .switchIfEmpty(Mono.error(new Exception("No Provider")))
                        .flatMap(provider-> provider.provide(location, type)))
                // 拿到第一个获取到的资源，如果获取不到资源就返回 empty，由于懒加载的，所以资源不会开销不会太大
                .next().switchIfEmpty(Mono.error(new InvalidResourceKeyException(key)));
    }

    private static final String BASE_PATH = "D:\\qs-server\\qs-project\\qs-netty\\resources";

    @Deprecated
    @SuppressWarnings("unchecked")
    public static <T> T loadAsset(String key){
        // 读取本地文件，查找key
        Path path = Paths.get(BASE_PATH, key); // 假设key 就是文件名，我们先扁平放置
        File file = path.toFile();
        // importer 导入对象
        String extension = FilenameUtils.getExtension(file.getName());
        T result = null;
        try {
            result = (T) ResourceImporter.importResourceReactively(extension, new FileInputStream(file)).block();
        } catch (FileNotFoundException ignored) {

        }
        return result;
    }


}