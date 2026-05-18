package icu.lyt0628.qs.core.domain.item;

import icu.lyt0628.qs.model.item.PropImplementType;
import lombok.Getter;

@Getter
public abstract class PropModelAdapter implements PropModel {
    private final String classId;
    private final boolean depletable;
    private final float cooldown;

    public PropModelAdapter(String classId, boolean depletable, float cooldown) {
        this.classId = classId;
        this.depletable = depletable;
        this.cooldown = cooldown;
    }

    public abstract PropImplementType getImplementType();

    @Override
    public boolean isHpEffectProp() {
        return getImplementType() == PropImplementType.HP_EFFECT_PROP;
    }

    @Override
    public HpEffectPropData getHpEffectPropData() {
        throw new RuntimeException();

    }
}
