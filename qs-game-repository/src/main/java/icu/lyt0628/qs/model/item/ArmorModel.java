package icu.lyt0628.qs.model.item;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
@Document
public class ArmorModel extends ItemModel {
    private ArmorType armorType;
    private ArmorSlot slot;
    private List<ArmorLevel> levels = new ArrayList<>();
}
