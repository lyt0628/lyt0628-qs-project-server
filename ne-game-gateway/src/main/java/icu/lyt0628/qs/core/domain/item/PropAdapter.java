package icu.lyt0628.qs.core.domain.item;

import icu.lyt0628.qs.model.item.ItemType;

public abstract class PropAdapter implements Prop {
    private final PropModel model;

    public PropAdapter(PropModel model) {
        this.model = model;
    }

    @Override
    public boolean isDepletable() {
        return model.isDepletable();
    }

    @Override
    public float getCooldown() {
        return model.getCooldown();
    }

    @Override
    public String getId() {
        return model.getClassId();
    }

    @Override
    public String getClassId() {
        return model.getClassId();
    }


    @Override
    public ItemType getItemType() {
        return ItemType.PROP;
    }

    @Override
    public void dispose() {

    }
}
