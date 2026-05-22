package top.kzre.neframework.resource;

import org.apache.commons.io.FilenameUtils;
import reactor.core.publisher.Mono;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;

/**
 * 基于 Java 标准 ClassLoader 的 classpath 资源提供者。
 * <p>
 * 使用 {@link ClassLoader#getResource(String)} 查找资源，
 * 通过 {@link FilenameUtils} 获取扩展名，并委托给 {@link ResourceImporter} 完成转换。
 */
public class ClassPathResourceProvider implements ResourceProvider {

    private static final String ID = "classpath";
    private final ClassLoader classLoader;

    /**
     * 使用当前线程上下文 ClassLoader。
     */
    public ClassPathResourceProvider() {
        this(Thread.currentThread().getContextClassLoader());
    }

    /**
     * 使用指定的 ClassLoader。
     */
    public ClassPathResourceProvider(ClassLoader classLoader) {
        this.classLoader = classLoader;
    }

    @Override
    public String getId() {
        return ID;
    }

    @Override
    public <T> Mono<T> provide(ResourceLocation location) {
        String internalId = location.getInternalId();
        if (internalId == null || internalId.isBlank()) {
            return Mono.error(new IllegalArgumentException("internalId must not be blank"));
        }

        // 1. 通过 ClassLoader 定位资源
        URL resourceUrl = classLoader.getResource(internalId);
        if (resourceUrl == null) {
            return Mono.error(new IllegalArgumentException(
                    "Classpath resource not found: " + internalId));
        }

        // 2. 提取扩展名
        String extension = FilenameUtils.getExtension(internalId);

        // 3. 打开流并委托给 ResourceImporter
        InputStream inputStream = classLoader.getResourceAsStream(internalId);
        if (inputStream == null) {
            return Mono.error(new IOException("Could not open stream for " + internalId));
        }
        return ResourceImporter.importResource(extension, inputStream, location.getType());
    }
}