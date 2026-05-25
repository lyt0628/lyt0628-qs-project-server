package icu.lyt0628.qs.core.domain.item;

import icu.lyt0628.qs.core.domain.character.support.BehaviourModuleSpec;

/**
 * 简单模组道具，玩家使用，所以也是实现为行为模组.
 * 我们约定行为模组的 action1 就是道具的使用行为
 * 服务器的一般道具不需要表现的，
 * 只有长期道具需要这个类来支持
 */
public class SimpleModuleProp extends PropAdapter {
    private final BehaviourModuleSpec module;


    public SimpleModuleProp(PropModel model, BehaviourModuleSpec module) {
        super(model);
        this.module = module;
        module.setContext(this);
    }

    @Override
    public boolean isValid() {
        return module.isValid();
    }

    @Override
    public void use() {
        module.action1();
    }

    @Override
    public void dispose() {
        module.dispose();
    }
}
