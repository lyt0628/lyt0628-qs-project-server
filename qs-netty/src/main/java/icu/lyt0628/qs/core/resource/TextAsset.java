package icu.lyt0628.qs.core.resource;

import java.nio.charset.StandardCharsets;

/**
 * 文本资源
 */
public class TextAsset extends AssetBase{

    public String getText(){
        return new String(getBytes(), StandardCharsets.UTF_8);
    }
}
