package icu.lyt0628.qs.core.domain.item;

import icu.lyt0628.qs.model.item.PropImplementType;

public interface PropFactoryRegistry {
    void registerByClassId(String propId, PropFactory factory);

    void registerByImplementType(PropImplementType implementType, PropFactory factory);
}
