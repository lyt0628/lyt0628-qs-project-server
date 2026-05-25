package icu.lyt0628.qs.model.prefab;

import icu.lyt0628.qs.model.item.ItemType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 可拾取物体的配置， 那么客户端就得一样用预制体配置了
 */
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Data
public class PickableItem extends BehaviourModel {
    private String itemId;
    private String itemClassId;
    private ItemType itemType;

    @Override
    public BehaviourType getType() {
        return BehaviourType.PICKABLE_ITEM;
    }
}
