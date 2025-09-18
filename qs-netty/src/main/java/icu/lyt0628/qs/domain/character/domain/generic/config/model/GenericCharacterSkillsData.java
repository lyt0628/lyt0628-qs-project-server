package icu.lyt0628.qs.domain.character.domain.generic.config.model;

import icu.lyt0628.qs.domain.character.domain.Skill;

import java.util.function.Supplier;

/**
 * @param skillA 技能槽，不限制类别， 角色技能总是固定的
 */
public record GenericCharacterSkillsData(Supplier<Skill> skillA) {
}
