package icu.lyt0628.qs.model.player;

import icu.lyt0628.qs.model.character.GenericCharacterEquipment;
import icu.lyt0628.qs.model.character.Talent;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * 玩家角色数据
 */
@Data
@Document
public class PlayerCharacter {
    @Id
    private String id;
    /**
     * 玩家id
     */
    private String playerId;
    /**
     * 玩家所拥有的角色id
     */
    private String characterId;
    /**
     * 等级
     */
    private int level;

    /**
     * 经验值
     */
    private int exp;

    /**
     * 角色的天赋加点
     */
    private Talent talent;
    /**
     * 玩家装备，只记录防具的部分.
     */
    GenericCharacterEquipment equipment;
}
