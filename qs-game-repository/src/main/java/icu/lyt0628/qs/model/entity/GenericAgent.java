package icu.lyt0628.qs.model.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * TODO 改为可重入的初始化
 * 一些简单的对象配置无需独立的document，使用组件预制体就好了。
 * 这里简单的含义是，在可预见的未来中，不会发生数据的动态变更。
 */
@NoArgsConstructor
@AllArgsConstructor
@Data
@Document
public class GenericAgent {
    /**
     * 实体id
     */
    @Id
    private String entityId;

    // 其他 Agent 数据配置


}
