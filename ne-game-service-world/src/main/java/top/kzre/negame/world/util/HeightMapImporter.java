package top.kzre.negame.world.util;

import icu.lyt0628.image.Image;
import icu.lyt0628.image.ImageFormat;
import icu.lyt0628.image.ImageReader;
import icu.lyt0628.image.ImageReaderFactory;
import reactor.core.publisher.Mono;
import top.kzre.neframework.engine.HeightMap;
import top.kzre.neframework.engine.HeightMapImpl;
import top.kzre.neframework.resource.ResourceImporter;

import java.io.InputStream;

public class HeightMapImporter extends ResourceImporter {

    private final ImageReaderFactory imageReaderFactory;

    public HeightMapImporter(ImageReaderFactory imageReaderFactory) {
        this.imageReaderFactory = imageReaderFactory;
    }

    @SuppressWarnings("unchecked")
    @Override
    protected <T> Mono<T> loadResource(String ext, InputStream inputStream, String typeName) {
        if (!typeName.equals(HeightMap.class.getName())) {
            return Mono.empty();
        }
        return Mono.fromCallable(() -> {
            ImageReader reader = imageReaderFactory.create(ImageFormat.RAW_PC_16);
            Image image = reader.read(inputStream, 513, 513);   // 固定高度图分辨率
            float[] data = new float[image.pixels().length];
            for (int i = 0; i < data.length; i++) {
                data[i] = image.pixels()[i].r();   // 归一化高度值
            }

            return (T) new HeightMapImpl(image.width(), data);
        });
    }

    @Override
    public String[] getExtends() {
        return new String[]{"raw"};
    }
}