package icu.lyt0628.qs.model.item;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * 储存了武器的实例级别数据
 */
@Data
@Document
public class WeaponInstance {
    /**
     * 我们所有的id 都使用自己生成的 id
     */
    @Id
    private String id;
    private String classId;
    /**
     * 武器模型的强化等级， 这个是更加细节的东西了
     */
    private Integer level;
    /**
     * 其他的像是词条,附加属性等数据
     */
}
