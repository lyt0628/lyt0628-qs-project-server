package icu.lyt0628.qs.model.entity;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;


@Data
public class EntityComponent {
    @Id
    private String id;
    /**
     * entityId 是 entity 的记录id，我们不该把别人的记录id设置为自己的数据库id
     */
    private String entityRid;
}
