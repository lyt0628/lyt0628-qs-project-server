package icu.lyt0628.qs.model.item;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.data.mongodb.core.mapping.Document;

@EqualsAndHashCode(callSuper = true)
@Data
@Document
public abstract class PropModel extends ItemModel {
    private boolean isDepletable;
    private float cooldown;
    //    private PropImplementType implementType; // TODO 我应该直接使用类型吗，还是继续使用这个 枚举. 这里应该直接使用类型才对
    private String module;

    public abstract PropImplementType getImplementType();
}
