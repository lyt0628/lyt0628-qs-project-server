package icu.lyt0628.qs.core.domain.item;

import icu.lyt0628.qs.model.item.PropImplementType;
import lombok.Getter;

@Getter
public class HpEffectPropModel extends PropModelAdapter implements HpEffectPropData {
    private final float hpRatio;
    private final float hpDelta;

    public HpEffectPropModel(String classId, boolean depletable, float cooldown, float hpRatio, float hpDelta) {
        super(classId, depletable, cooldown);
        this.hpRatio = hpRatio;
        this.hpDelta = hpDelta;
    }


    @Override
    public PropImplementType getImplementType() {
        return PropImplementType.HP_EFFECT_PROP;
    }

    @Override
    public HpEffectPropData getHpEffectPropData() {
        return this;
    }


}
