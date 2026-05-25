package top.kzre.negame.world.util;

import icu.lyt0628.image.Image;
import icu.lyt0628.image.ImageFormat;
import icu.lyt0628.image.ImageReader;
import icu.lyt0628.image.ImageReaderFactory;
import reactor.core.publisher.Mono;
import top.kzre.neframework.engine.HolesMap;
import top.kzre.neframework.engine.HolesMapImpl;
import top.kzre.neframework.resource.ResourceImporter;

import java.io.InputStream;

public class HolesMapImporter extends ResourceImporter {

    private final ImageReaderFactory imageReaderFactory;

    public HolesMapImporter(ImageReaderFactory imageReaderFactory) {
        this.imageReaderFactory = imageReaderFactory;
    }

    @SuppressWarnings("unchecked")
    @Override
    protected <T> Mono<T> loadResource(String ext, InputStream inputStream, String typeName) {
        if (!typeName.equals(HolesMap.class.getName())) {
            return Mono.empty();
        }
        return Mono.fromCallable(() -> {
            ImageReader reader = imageReaderFactory.create(ImageFormat.RAW_PC_16);
            Image image = reader.read(inputStream, 512, 512);   // 与高度图分辨率一致
            boolean[] holes = new boolean[image.pixels().length];
            for (int i = 0; i < holes.length; i++) {
                // 黑色(0) = 洞 → true，白色(65535) = 地面 → false
                holes[i] = image.pixels()[i].r() < 0.5f;
            }
            return (T) new HolesMapImpl(image.width(), holes);
        });
    }

    @Override
    public String[] getExtends() {
        return new String[]{"raw"};
    }
}