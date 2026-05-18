package icu.lyt0628.qs.api.dto;

import icu.lyt0628.qs.core.domain.item.UseWeaponSkillStage;

public record GenericCharacterUseSkillCommandDto(String selfId,
                                                 String[] targetIds,
                                                 UseWeaponSkillStage stage) {
}
