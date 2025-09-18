package icu.lyt0628.qs.model.resourcemanager;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.List;

/**
 * 用来存储资源元信息的文档
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Document
public class ResourceLocation {
    /**
     * 资源的引用 id 就是唯一的 key
     */
    @Id
    private String id;
    /**
     * 资源的类型完整限定名
     */
    private String resourceType;
    private String providerId;
    private String internalId;
    private List<String> dependencies = new ArrayList<>();
}
