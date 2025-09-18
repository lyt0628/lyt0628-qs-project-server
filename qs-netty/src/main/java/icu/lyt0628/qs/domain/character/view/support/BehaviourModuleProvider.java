package icu.lyt0628.qs.domain.character.view.support;

/**
 * 行为模组的服务提供者
 */
public interface BehaviourModuleProvider {
    /**
     * 我们依靠约定的名称来查找武器。
     * 要求名模块名称为
     * lmw_<classid> 的形式
     */
    BehaviourModuleSpec require(String moduleId);
    void release(BehaviourModuleSpec module);
}
