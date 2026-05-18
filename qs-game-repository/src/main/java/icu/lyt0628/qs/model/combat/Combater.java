package icu.lyt0628.qs.model.combat;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * 全局战斗数据配置表
 */
@Data
@Document
@Deprecated
public class Combater {
    /**
     * 实体 id
     */
    @Id
    private String entityId;

    /**
     * 生命值
     */
    private float health;
    /**
     * 魔力值
     */
    private float mana;
    /**
     * 攻击力
     */
    private float attackPower;
    /**
     * 魔法攻击力
     */
    private float magicPower;
    /**
     * 防御力
     */
    private float defence;
    /**
     * 魔法防御力
     */
    private float magicDefence;


}
