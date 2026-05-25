package icu.lyt0628.qs.model.entity;

import icu.lyt0628.qs.model.item.ItemType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.springframework.data.mongodb.core.mapping.Document;

@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Data
@Document
public class PickableItem extends EntityComponent {
    private String itemId;
    private String itemClassId;
    private ItemType itemType;
}
