package icu.lyt0628.qs.domain.item.prop.factory;

import icu.lyt0628.qs.model.item.PropImplementType;

public interface PropFactoryRegistry {
    void registerByClassId(String propId, PropFactory factory);
    void registerByImplementType(PropImplementType implementType, PropFactory factory);
}
