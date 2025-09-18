package icu.lyt0628.qs.api.dto;

import icu.lyt0628.qs.model.combat.Combater;
import icu.lyt0628.qs.model.entity.GenericCharacter;
import lombok.Data;

/**
 * 请求一个GenericCharacter 的实体配置
 */
@Data
public class GenericCharacterRespDto {
    /**
     * 核心数据 Character
     */
    private GenericCharacter character;
    /**
     * 战斗数据模型，当 character.isCombater 为 true 是有效
     */
    private Combater combaterModel;
}
