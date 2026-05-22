package top.kzre.negame.world.prefab;


import icu.lyt0628.physics.api.math.Quaternion;
import icu.lyt0628.physics.api.math.Vector3;
import lombok.extern.slf4j.Slf4j;
import top.kzre.neframework.engine.GameObject;
import top.kzre.neframework.engine.GameWorld;
import top.kzre.negame.world.prefab.handler.ComponentHandlerRegistry;
import top.kzre.negame.world.prefab.model.BehaviourModel;
import top.kzre.negame.world.prefab.model.Prefab;

import java.util.List;
import java.util.Optional;

@Slf4j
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
        // 创建根 GameObject（无论预制体是否存在）
        GameObject root = world.createGameObject();
        root.getTransform().setPosition(position);
        root.getTransform().setRotation(rotation);

        if (parent != null) {
            root.getTransform().setParent(parent.getTransform());
        }

        // 尝试获取预制体模板
        Optional<Prefab> template = registry.get(prefabId);
        if (template.isPresent()) {
            Prefab prefab = template.get();
            // 装配组件
            applyComponents(root, prefab.getComponents());
            // 递归实例化子预制体
            for (Prefab child : prefab.getChildren()) {
                instantiateChild(child, world, root);
            }
        } else {
            log.warn("Prefab not found: {}, creating empty GameObject", prefabId);
            // 没有预制体，仅返回空 GameObject，业务方会添加必要组件（如 Entity）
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