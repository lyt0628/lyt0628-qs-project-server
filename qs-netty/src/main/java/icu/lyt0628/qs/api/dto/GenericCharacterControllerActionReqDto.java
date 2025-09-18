package icu.lyt0628.qs.api.dto;


/**
 * 执行Generic行动请求
 */
public record GenericCharacterControllerActionReqDto(GenericCharacterControllerAction type,
                                                     GenericCharacterMoveCommandDto moveCommand,
                                                     GenericCharacterUseSkillCommandDto useWeaponSkillACommand) {
}
