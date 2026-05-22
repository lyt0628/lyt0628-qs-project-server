package top.kzre.negame.world.prefab;


import icu.lyt0628.physics.api.math.Quaternion;
import icu.lyt0628.physics.api.math.Vector3;
import top.kzre.neframework.engine.GameObject;
import top.kzre.neframework.engine.GameWorld;
import top.kzre.negame.world.prefab.handler.ComponentHandlerRegistry;
import top.kzre.negame.world.prefab.model.BehaviourModel;
import top.kzre.negame.world.prefab.model.Prefab;

import java.util.List;

public class PrefabInstantiator {

    private final PrefabRegistry registry;
    private final ComponentHandlerRegistry handlerRegistry;

    public PrefabInstantiator(PrefabRegistry registry, ComponentHandlerRegistry handlerRegistry) {
        this.registry = registry;
        this.handlerRegistry = handlerRegistry;
    }


    /**
     * 同步实例化一个预制体（包括子预制体），挂载到指定父节点下。
     * 必须在世界主线程中调用。
     *
     * @param prefabId 预制体 ID
     * @param world    目标世界
     * @param position 初始位置
     * @param rotation 初始旋转
     * @param parent   父 GameObject（null 表示根对象）
     * @return 创建的根 GameObject
     */
    public GameObject instantiate(String prefabId, GameWorld world,
                                  Vector3 position, Quaternion rotation,
                                  GameObject parent) {
        Prefab template = registry.get(prefabId)
                .orElseThrow(() -> new IllegalArgumentException("Unknown prefab: " + prefabId));

        // 创建根 GameObject
        GameObject root = world.createGameObject();
        root.getTransform().setPosition(position);
        root.getTransform().setRotation(rotation);

        if (parent != null) {
            root.getTransform().setParent(parent.getTransform());
        }

        // 装配当前预制体的组件
        applyComponents(root, template.getComponents());

        // 递归实例化子预制体（子节点的位置/旋转相对于父节点，由预制体定义决定）
        for (Prefab childTemplate : template.getChildren()) {
            // 子预制体的变换通常在预制体数据中，此处简化：子节点使用世界原点，实际应从子预制体数据获取
            instantiateChild(childTemplate, world, root);
        }

        return root;
    }

    private void instantiateChild(Prefab childTemplate, GameWorld world, GameObject parent) {
        // 直接调用 instantiate，但子预制体可能本身也是一个预制体引用？
        // 假设 childTemplate 是内联的完整定义，不是引用 ID
        GameObject child = world.createGameObject();
        child.getTransform().setParent(parent.getTransform());
        applyComponents(child, childTemplate.getComponents());

        for (Prefab grandChild : childTemplate.getChildren()) {
            instantiateChild(grandChild, world, child);
        }
    }

    private void applyComponents(GameObject go, List<BehaviourModel> models) {
        for (BehaviourModel model : models) {
            handlerRegistry.apply(go, model);
        }
    }

}