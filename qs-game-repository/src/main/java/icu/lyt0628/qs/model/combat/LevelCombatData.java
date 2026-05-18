package icu.lyt0628.qs.model.combat;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

/**
 * 角色在某一等级的战斗数据
 */
@Data
@Table
public class LevelCombatData {
    @Id
    private Long id;
    private String key;
    private Integer level;
    private float health;
    private float mana;
    private float attackPower;
    private float magicPower;
    private float defense;
    private float magicDefense;
    private float criticalRate;
}
