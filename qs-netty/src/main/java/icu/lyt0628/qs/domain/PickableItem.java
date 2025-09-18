package icu.lyt0628.qs.domain;

import icu.lyt0628.qs.core.world.components.ObjectBehaviourBase;
import icu.lyt0628.qs.model.item.ItemType;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

/**
 * 可拾取物品，本身只有简单的物品数据
 */
@RequiredArgsConstructor
@Getter
@Setter
public class PickableItem extends ObjectBehaviourBase {
    private final String itemId;
    private final ItemType itemType;
    /**
     * 物品是否已经被拾取过了
     */
    private boolean picked;
}