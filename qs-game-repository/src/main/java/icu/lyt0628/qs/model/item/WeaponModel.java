package icu.lyt0628.qs.model.item;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.List;

/**
 * 保存weapon 的类型级别数据
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Document
public class WeaponModel extends ItemModel {
    // TODO 转到内部文档

    private WeaponType type;
    /**
     * 如果随着等级有行为的增加，那也应该是脚本的逻辑
     */
    private WeaponImplementType implementType;
    /**
     * 用于实现武器行为的模组id
     */
    private String module;
    private List<WeaponLevel> levels = new ArrayList<>();
}
