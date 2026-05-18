package icu.lyt0628.qs.api.dto;

import icu.lyt0628.qs.core.domain.item.UseWeaponSkillStage;
import lombok.Data;


@Data
public class GenericCharacterActionReqDto {
    private String entityId;
    private GenericCharacterAction action;
    private String[] targetIds;
    private UseWeaponSkillStage stage;
}
