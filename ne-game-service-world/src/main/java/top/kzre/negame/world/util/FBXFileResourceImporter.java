package top.kzre.negame.world.util;

import icu.lyt0628.qs.jfbx.FBXFile;
import icu.lyt0628.qs.jfbx.FBXFormatException;
import icu.lyt0628.qs.jfbx.FBXLoader;
import reactor.core.publisher.Mono;
import top.kzre.neframework.resource.ResourceImporter;

import java.io.IOException;
import java.io.InputStream;

public class FBXFileResourceImporter extends ResourceImporter {

    @SuppressWarnings("unchecked")
    @Override
    protected <T> Mono<T> loadResource(String ext, InputStream inputStream, String typeName) {
        try {
            if (!FBXFile.class.isAssignableFrom(Class.forName(typeName))) {
                return Mono.empty();
            }
        } catch (ClassNotFoundException e) {
            return Mono.error(new IllegalArgumentException("typeName is invalid"));
        }

        FBXFile f;
        try {
            f = FBXLoader.loadFBXFile(inputStream);
        } catch (IOException | FBXFormatException e) {
            return Mono.error(e);
        }
        return Mono.just((T) f);
    }

    @Override
    public String[] getExtends() {
        return new String[]{"fbx"};
    }

}
