package icu.lyt0628.qs.model.item;


import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Document
public class Armor {
    @Id
    private String id;
    private String classId;
    /**
     * 武器模型的强化等级， 这个是更加细节的东西了
     */
    private Integer level;
    /**
     * 武器得到的经验值
     */
    private int exp;
}
