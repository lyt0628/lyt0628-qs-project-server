package icu.lyt0628.qs.model.story;

import icu.lyt0628.qs.model.item.ItemReference;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ItemReward {
    private ItemReference item;
    private int count;
}
