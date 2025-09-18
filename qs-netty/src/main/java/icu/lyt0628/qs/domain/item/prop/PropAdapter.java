package icu.lyt0628.qs.domain.item.prop;

import icu.lyt0628.qs.domain.item.Prop;
import icu.lyt0628.qs.model.item.ItemType;

public abstract class PropAdapter implements Prop {
    private final PropModel model;

    public PropAdapter(PropModel model) {
        this.model = model;
    }

    @Override
    public void use() {

    }

    @Override
    public String getId() {
        return model.id();
    }

    @Override
    public String getClassId() {
        return model.classId();
    }


    @Override
    public ItemType getItemType() {
        return ItemType.PROP;
    }

    @Override
    public void dispose() {

    }
}
