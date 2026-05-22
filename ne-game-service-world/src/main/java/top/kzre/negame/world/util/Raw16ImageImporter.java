package top.kzre.negame.world.util;

import icu.lyt0628.image.Image;
import icu.lyt0628.image.ImageFormat;
import icu.lyt0628.image.ImageReader;
import icu.lyt0628.image.ImageReaderFactory;
import reactor.core.publisher.Mono;
import top.kzre.neframework.resource.ResourceImporter;

import java.io.InputStream;

/**
 * 导入 RAW16 PC 格式的高度图（固定 513x513 尺寸），返回 {@link Image}。
 */
public class Raw16ImageImporter extends ResourceImporter {

    private final ImageReaderFactory imageReaderFactory;

    public Raw16ImageImporter(ImageReaderFactory imageReaderFactory) {
        this.imageReaderFactory = imageReaderFactory;
    }

    @SuppressWarnings("unchecked")
    @Override
    protected <T> Mono<T> loadResource(String ext, InputStream inputStream, String typeName) {
        try {
            if(!Image.class.isAssignableFrom(Class.forName(typeName))){
                return Mono.empty();
            }
        } catch (ClassNotFoundException e) {
            return Mono.error(e);
        }
        return Mono.fromCallable(() -> {
            ImageReader reader = imageReaderFactory.create(ImageFormat.RAW_PC_16);
            Image image = reader.read(inputStream, 513, 513);
            return (T)image;
        });
    }

    @Override
    public String[] getExtends() {
        return new String[]{"raw"};
    }
}