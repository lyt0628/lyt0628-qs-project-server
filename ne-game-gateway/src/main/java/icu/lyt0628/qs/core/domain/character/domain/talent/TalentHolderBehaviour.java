package icu.lyt0628.qs.core.domain.character.domain.talent;

import top.kzre.neframework.engine.ObjectBehaviourBase;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class TalentHolderBehaviour extends ObjectBehaviourBase implements TalentHolder{
    private Talent talent;
}