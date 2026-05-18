package icu.lyt0628.qs.core.resource;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 资源导入器，负责将原始文件导入为系统内部对象
 */
public abstract class ResourceImporter {
    private static final List<ResourceImporter> importers = new ArrayList<>();

    /**
     * 注册资源导入器
     */
    public static void register(ResourceImporter importer){
        importers.add(importer);
    }

    public abstract  <T> Mono<T> loadResource(String ext, InputStream inputStream);

    /**
     * 这个导入器支持的拓展名
     */
    public abstract String[] getExtends();

    public static <T> Mono<T> importResourceReactively(String ext, InputStream inputStream){
        return Flux.fromIterable(importers)
                .filter(i -> Arrays.asList(i.getExtends()).contains(ext))
                .next()
                .flatMap(importer -> importer.<T>loadResource(ext, inputStream))
                .switchIfEmpty(Mono.error(new Exception("Unknown Exception")));
    }
}
