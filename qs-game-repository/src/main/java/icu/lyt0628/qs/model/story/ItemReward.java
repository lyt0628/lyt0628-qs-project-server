package icu.lyt0628.qs.model.story;

import icu.lyt0628.qs.model.item.ItemKey;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ItemReward {
    private ItemKey item;
    private int count;
}
