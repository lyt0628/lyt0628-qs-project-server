package icu.lyt0628.qs.model.item;

import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class HPEffectPropModel extends PropModel {
    private float radio;
    private float delta;

    @Override
    public PropImplementType getImplementType() {
        return PropImplementType.HP_EFFECT_PROP;
    }
}
