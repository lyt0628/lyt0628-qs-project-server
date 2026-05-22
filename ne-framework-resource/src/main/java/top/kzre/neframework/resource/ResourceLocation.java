package top.kzre.neframework.resource;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

/**
 * 用来存储资源元信息的文档
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ResourceLocation {
    /**
     * 资源的引用 id 就是唯一的 key
     */
    private String id;
    /**
     * 用来索引资源的key
     */
    private String key;
    private String providerId;
    private String internalId;
    private String type;
    private List<String> dependencies = new ArrayList<>();
}
