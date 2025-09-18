package icu.lyt0628.qs.model.item;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * 表示一个Weapon的实际实例，当然，被用户持有后才有效，
 */
@Data
@Document
public class Weapon {
    @Id
    private String id;
    /**
     * 武器的种类id
     */
    private String classId;
    /**
     * 武器实例的强化等级
     */
    private Integer level;
    /**
     * 武器的实现方式
     */
    private WeaponImplementType implementType;
}