package icu.lyt0628.qs.core.domain.item;

import icu.lyt0628.qs.model.item.WeaponImplementType;
import icu.lyt0628.qs.model.item.WeaponModel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import top.kzre.neframework.engine.GameObject;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class WeaponFactoryContextImpl implements WeaponFactoryContext {
    private String id;
    private int level;
    private int exp;
    private String classId;
    // Weapon 有实例级别的数据,所以需要划分多个层级
    private WeaponModel model;
    private WeaponImplementType implementType;
    private GameObject gameObject;
    private String module;
}