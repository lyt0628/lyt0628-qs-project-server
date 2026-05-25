package icu.lyt0628.qs.core.model;

import icu.lyt0628.qs.model.item.ArmorSlot;
import icu.lyt0628.qs.model.item.ItemType;


public record ItemStack(String itemId, String classId, ItemType itemType, int amount, ArmorSlot armorSlot) {

    public boolean isEmpty() {
        return amount == 0;
    }
}
