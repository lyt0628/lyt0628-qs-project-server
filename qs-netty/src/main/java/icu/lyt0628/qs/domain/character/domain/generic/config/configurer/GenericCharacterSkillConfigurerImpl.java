package icu.lyt0628.qs.domain.character.domain.generic.config.configurer;

import icu.lyt0628.hierarchyconfigurer.ParentBuilderConfigurerBase;
import icu.lyt0628.qs.domain.character.domain.Skill;
import icu.lyt0628.qs.domain.character.domain.generic.config.model.GenericCharacterSkillsData;

import java.util.function.Supplier;

public class GenericCharacterSkillConfigurerImpl
    extends ParentBuilderConfigurerBase<GenericCharacterSkillsData,
        GenericCharacterSkillConfigurerImpl,
        GenericCharacterSkillConfigurer>
    implements GenericCharacterSkillConfigurer{
    private Supplier<Skill> skillA;

    @Override
    public GenericCharacterSkillConfigurer skillA(Supplier<Skill> skill) {
        this.skillA = skill;
        return this;
    }

    @Override
    protected GenericCharacterSkillsData doBuild() {
        return new GenericCharacterSkillsData(skillA);
    }
}
