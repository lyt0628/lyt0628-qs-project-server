package icu.lyt0628.qs.core.resource_manager;

import icu.lyt0628.image.Image;
import icu.lyt0628.image.ImageFormat;
import icu.lyt0628.image.ImageReader;
import icu.lyt0628.image.ImageReaderFactory;
import icu.lyt0628.qs.model.resourcemanager.ResourceLocation;
import icu.lyt0628.qs.model.resourcemanager.ResourceTypes;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Objects;

/**
 * 本地文件系统的资源加载
 */
@Slf4j
@Component
public class LocalFileSystemResourceProvider implements ResourceProvider{
    private static final String BASE_PATH = "D:\\qs-server\\resources";
    private final ImageReader raw16pcImageReader;

    public LocalFileSystemResourceProvider(ImageReaderFactory imageReaderFactory) {
        raw16pcImageReader = imageReaderFactory.create(ImageFormat.RAW_PC_16);
    }

    @Override
    public String getId() {
        return "local";
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T> Mono<T> provide(Class<T> type, ResourceLocation location) {
        Path path = Paths.get(BASE_PATH, location.getInternalId());
        File file = path.toFile();
        if(!file.exists()){ // 不存在文件，直接返回
            log.info(file.getAbsolutePath());
            return Mono.empty();
        }

        // 513x513 的 raw16 地形图片，这个麻烦是因为 raw 文件本身不具备完整的元信息
        if(Objects.equals(location.getResourceType(), ResourceTypes.TERRAIN_HEIGHT_MAP_RAW16_PC_513x513)){
            if(type.isAssignableFrom(Image.class)){
                T image = (T) raw16pcImageReader.read(path.toFile().getPath(), 513, 513);
                return Mono.just(image);
            }
            // 模型文件应该加载为 Prefab 带有的组件是 MeshHolder
        }else if (Objects.equals(location.getResourceType(), ResourceTypes.FBX)){
            // TODO 把 fbx 文件读成 prefab，仅给出模型，我们先默认读的所有模型文件格式都使用fbx，
            // fbx 的解析放外部





            return Mono.empty();
        }

        // 文件->资源, 现在直接硬编码就好
        return Mono.empty();
    }
}
