package icu.lyt0628.qs.core.resource;

import icu.lyt0628.qs.jfbx.FBXFile;
import icu.lyt0628.qs.jfbx.FBXFormatException;
import icu.lyt0628.qs.jfbx.FBXLoader;
import reactor.core.publisher.Mono;

import java.io.IOException;
import java.io.InputStream;

public class FBXFileResourceImporter extends ResourceImporter{

    @SuppressWarnings("unchecked")
    @Override
    public <T> Mono<T> loadResource(String ext, InputStream inputStream) {
        FBXFile f;
        try {
            f = FBXLoader.loadFBXFile(inputStream);
        } catch (IOException | FBXFormatException e) {
            return Mono.error(e);
        }
        return Mono.just((T)f);
    }

    @Override
    public String[] getExtends() {
        return new String[]{"fbx"};
    }

}
