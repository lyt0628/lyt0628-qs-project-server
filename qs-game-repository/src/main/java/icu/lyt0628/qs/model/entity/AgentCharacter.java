package icu.lyt0628.qs.model.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * 这个模块放所有 实体的配置。也就是直接被
 * belongs_to Entity 的家伙. 标志是 存在 entityRid 属性
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Document
@NoArgsConstructor
@AllArgsConstructor
public class AgentCharacter extends EntityComponent {
    private int level;
    /**
     * @see icu.lyt0628.qs.model.agent.AgentCharacterModel
     */
    private String classId;
}
