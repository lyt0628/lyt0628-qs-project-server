package icu.lyt0628.qs.domain.item.prop.factory;

import icu.lyt0628.qs.core.world.components.GameObject;
import icu.lyt0628.qs.model.item.PropImplementType;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 道具没有实例级别数据,一个简单工厂就可以完成构造了
 */
@Data
@AllArgsConstructor
public class PropFactoryContextImpl implements PropFactoryContext{
    private GameObject gameObject;
    private String propId;
    private PropImplementType implementType;
}
