package icu.lyt0628.qs.model.agent;

import icu.lyt0628.qs.model.character.GenericCharacterEquipment;
import icu.lyt0628.qs.model.combat.LevelCombatData;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.HashMap;
import java.util.Map;

/**
 * genericCharacter + 脚本控制的 角色
 */
@Document
@Data
public class GenericCharacterAgentModel {
    @Id
    private String id;
    /**
     * 控制脚本
     */
    private String script;

    /**
     * @see icu.lyt0628.qs.model.character.CharacterCombatData
     */
    LevelCombatData combatData;

    /**
     * 装备配置。初始化工厂做，如果要切换武器脚本自己协议好
     */
    private GenericCharacterEquipment equipment;

    ///  等级覆盖初始设置

    private Map<Integer, GenericCharacterAgentLevel> levelMap = new HashMap<>();
}