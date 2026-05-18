package icu.lyt0628.qs.model.character;

import icu.lyt0628.qs.model.combat.LevelCombatData;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;


/**
 * 全局的等级战斗数据配置
 */
@Document
public class CharacterCombatData {
    @Id
    private String id;

    /**
     * 外部角色的id。
     */
    private String refId;

    /**
     * 当前配置等级
     */
    private int level;

    /**
     * 当前配置的战斗数据
     */
    private LevelCombatData combatData;
}
