package icu.lyt0628.qs.model.agent;

import icu.lyt0628.qs.model.combat.LevelCombatData;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.HashMap;
import java.util.Map;

/**
 * 行动队列控制的角色
 */
@NoArgsConstructor
@AllArgsConstructor
@Data
@Document
public class AgentCharacterModel {
    @Id
    private String id;

    private String characterId;
    /**
     * 控制脚本
     */
    private String script;
    /**
     * 行动模组
     */
    private Map<String, String> actions = new HashMap<>();


    ///  等级覆盖初始设置
    private Map<Integer, AgentCharacterLevel> levelMap = new HashMap<>();

}