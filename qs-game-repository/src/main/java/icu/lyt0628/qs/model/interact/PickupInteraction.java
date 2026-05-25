package icu.lyt0628.qs.model.interact;

import icu.lyt0628.qs.model.item.ItemType;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 拾取的交互移到独立的 interable 实现
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class PickupInteraction extends Interaction {
    // 需要两个数据， 物体类型，实例id
    private ItemType itemType;
    /**
     * 物品id，对于武器是实例id，对于道具则是交互类型id
     */
    private String itemId;

    @Override
    public InteractionType getType() {
        return InteractionType.PICKUP;
    }
}
