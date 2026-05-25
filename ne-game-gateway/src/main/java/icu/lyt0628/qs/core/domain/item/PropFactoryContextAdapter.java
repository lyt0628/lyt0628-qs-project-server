package icu.lyt0628.qs.core.domain.item;


import icu.lyt0628.qs.model.item.PropImplementType;
import lombok.AllArgsConstructor;
import lombok.Data;
import top.kzre.neframework.engine.GameObject;

/**
 * 道具没有实例级别数据,一个简单工厂就可以完成构造了
 */
@Data
@AllArgsConstructor
public class PropFactoryContextAdapter implements PropFactoryContext {
    private GameObject gameObject;
    private String propId;
    private PropImplementType implementType;
    private String module;
    private PropModel model;
}
