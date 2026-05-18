package icu.lyt0628.qs.core.resource;


import icu.lyt0628.image.ImageFormat;
import icu.lyt0628.image.ImageReader;
import icu.lyt0628.image.ImageReaderFactory;
import icu.lyt0628.qs.model.ResourceLocation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FilenameUtils;
import org.springframework.stereotype.Component;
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
@Component
public class LocalFileSystemResourceProvider implements ResourceProvider{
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
    public <T> Mono<T> provide(ResourceLocation location, Class<T> type) {
        // 查找原始文件
        Path path = Paths.get(BASE_PATH, location.getInternalId());
        File file = path.toFile();
        String extension = FilenameUtils.getExtension(file.getName());
        try {
            return ResourceImporter.importResourceReactively(extension, new FileInputStream(file));
        } catch (FileNotFoundException e) {
            return Mono.error(e);
        }
        // 加载
        // 513x513 的 raw16 地形图片，这个麻烦是因为 raw 文件本身不具备完整的元信息
//        if(Objects.equals(location.getResourceType(), ResourceTypes.TERRAIN_HEIGHT_MAP_RAW16_PC_513x513)){
//            if(type.isAssignableFrom(Image.class)){
//                T image = (T) raw16pcImageReader.read(path.toFile().getPath(), 513, 513);
//                return Mono.just(image);
//            }
//            // 模型文件应该加载为 Prefab 带有的组件是 MeshHolder
//        }

    }

}
