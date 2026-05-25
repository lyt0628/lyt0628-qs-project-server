package icu.lyt0628.qs.core.domain.character.domain.talent;

import lombok.Getter;
import lombok.Setter;
import top.kzre.neframework.engine.ObjectBehaviourBase;

@Setter
@Getter
public class TalentHolderBehaviour extends ObjectBehaviourBase implements TalentHolder {
    private Talent talent;
}