package icu.lyt0628.qs.model.item;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.data.mongodb.core.mapping.Document;

@EqualsAndHashCode(callSuper = true)
@Data
@Document
public class PropModel extends ItemModel{
    private PropImplementType implementType;
}
