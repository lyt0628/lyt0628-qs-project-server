package icu.lyt0628.qs.model.item;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * 保存weapon 的类型级别数据
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Document
public class WeaponModel extends ItemModel {
    /**
     * 最大生命值加成
     */
    private float healthBuff;
    /**
     * 魔力量最大容量加成
     */
    private float manaBuff;
    /**
     * 攻击力加成
     */
    private float attackBuff;
    /**
     * 魔法攻击加成
     */
    private float magicBuff;
    private WeaponType type;
    private WeaponImplementType implementType;
}
