package icu.lyt0628.qs.model.dialog;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * NPCLine 直接作为聚合根DialogNode 的一部分，
 * 是否删掉 id 属性
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class NPCLine {
    // TODO 移到外部层级
    private String content;
}
