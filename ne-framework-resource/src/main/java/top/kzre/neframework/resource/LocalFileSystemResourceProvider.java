package top.kzre.neframework.resource;


import icu.lyt0628.image.ImageFormat;
import icu.lyt0628.image.ImageReader;
import icu.lyt0628.image.ImageReaderFactory;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FilenameUtils;
import reactor.core.publisher.Mono;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * 本地文件系统的资源加载
 */
@Slf4j
public class LocalFileSystemResourceProvider implements ResourceProvider {
    private static final String BASE_PATH = "D:\\qs-server\\qs-project\\qs-netty\\resources";
    private final ImageReader raw16pcImageReader;

    public LocalFileSystemResourceProvider(ImageReaderFactory imageReaderFactory) {
        raw16pcImageReader = imageReaderFactory.create(ImageFormat.RAW_PC_16);
    }

    @Override
    public String getId() {
        return "local";
    }


    @Override
    public <T> Mono<T> provide(ResourceLocation location) {
        // 查找原始文件
        Path path = Paths.get(BASE_PATH, location.getInternalId());
        File file = path.toFile();
        String extension = FilenameUtils.getExtension(file.getName());
        try {
            return ResourceImporter.importResource(extension, new FileInputStream(file), location.getType());
        } catch (FileNotFoundException e) {
            return Mono.error(e);
        }

    }

}
