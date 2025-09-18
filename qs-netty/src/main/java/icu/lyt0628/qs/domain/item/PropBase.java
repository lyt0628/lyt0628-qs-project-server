package icu.lyt0628.qs.domain.item;

import icu.lyt0628.qs.model.item.ItemType;
import lombok.Getter;


@Getter
public abstract class PropBase extends ItemAdapter implements Prop {

    public PropBase(String id, String classId, String description) {
        super(id, classId, description);
    }

    @Override
    public ItemType getItemType() {
        return ItemType.PROP;
    }
}
