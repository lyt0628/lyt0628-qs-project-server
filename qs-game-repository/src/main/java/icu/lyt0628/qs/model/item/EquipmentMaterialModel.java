package icu.lyt0628.qs.model.item;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * 武器或防具的升级材料
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Document
public class EquipmentMaterialModel extends ItemModel {
    /**
     * 单个该材料能提供的经验值
     */
    private int exp;
}
