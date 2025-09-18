package icu.lyt0628.qs.domain.character.domain.generic.config.configurer;

import icu.lyt0628.qs.domain.character.domain.Skill;

import java.util.function.Supplier;

public interface GenericCharacterSkillConfigurer {
    /**
     * 明显，技能也是有状态的，所以也得是一个工厂
     */
    GenericCharacterSkillConfigurer skillA(Supplier<Skill> skill);
}
