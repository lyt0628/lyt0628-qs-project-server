package icu.lyt0628.qs.core.domain.item;

/**
 * db model->domain model -factory-> domain
 */
public interface PropModel {
    String getClassId();

    boolean isDepletable();

    boolean isHpEffectProp();

    HpEffectPropData getHpEffectPropData();

    float getCooldown();

}
