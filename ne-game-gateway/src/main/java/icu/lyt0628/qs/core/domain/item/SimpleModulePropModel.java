package icu.lyt0628.qs.core.domain.item;

import icu.lyt0628.qs.model.item.PropImplementType;

public class SimpleModulePropModel extends PropModelAdapter {


    public SimpleModulePropModel(String classId, boolean depletable, float cooldown) {
        super(classId, depletable, cooldown);
    }

    @Override
    public PropImplementType getImplementType() {
        return PropImplementType.SIMPLE_MODULE_PROP;
    }
}
