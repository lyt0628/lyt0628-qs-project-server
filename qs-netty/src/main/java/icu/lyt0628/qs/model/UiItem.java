package icu.lyt0628.qs.model;

import icu.lyt0628.qs.model.item.ItemType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class UiItem {
    private String id;
    private String name;
    private String image;
    private int count; // 如果是 武器之类的实例的话，这个属性没用
    private ItemType type;
}
