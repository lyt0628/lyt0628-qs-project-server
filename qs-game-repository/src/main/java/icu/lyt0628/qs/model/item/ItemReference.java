package icu.lyt0628.qs.model.item;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 对一个物品的引用.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ItemReference {
    private String itemId;
    private ItemType itemType;
}
