package icu.lyt0628.qs.core.domain;

import top.kzre.neframework.engine.ObjectBehaviourBase;
import icu.lyt0628.qs.model.item.ItemType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 可拾取物品，本身只有简单的物品数据
 * 额外做一个文档，监听角色死亡的时候，查询文档问是否有掉落物，有的话，就然后放上去。与角色实体接藕，
 * 注意掉落物什么的，在实体产生的时候预加载。
 */
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter // 设置 setter 允许重入
public class PickableItem extends ObjectBehaviourBase {
    private String itemId;
    private String itemClassId;
    private ItemType itemType;
    /**
     * 物品是否已经被拾取过了
     */
    private boolean picked;
}