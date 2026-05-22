package top.kzre.negame.world.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import top.kzre.negame.world.prefab.DefaultPrefabRegistry;
import top.kzre.negame.world.prefab.PrefabInstantiator;
import top.kzre.negame.world.prefab.PrefabRegistry;
import top.kzre.negame.world.prefab.handler.*;

@Configuration
public class PrefabConfig {

    /**
     * 预制体注册表：存储所有预制体模板（按 ID 索引）。
     */
    @Bean
    public PrefabRegistry prefabRegistry() {
        return new DefaultPrefabRegistry();
    }

    /**
     * 组件处理器注册表：负责将 BehaviourModel 应用到 GameObject 上。
     * 每种组件类型对应一个 ComponentHandler。
     */
    @Bean
    public ComponentHandlerRegistry componentHandlerRegistry() {
        ComponentHandlerRegistry registry = new ComponentHandlerRegistry();
        registry.register(new CapsuleColliderHandler());
        registry.register(new BoxColliderHandler());
        registry.register(new MeshHolderHandler());
        registry.register(new MeshColliderHandler());
        registry.register(new KinematicCharacterControllerHandler());
        // 后续可按需添加其他 Handler（如 TerrainHandler，但目前地形由 WorldManagerImpl 单独处理）
        return registry;
    }

    /**
     * 预制体实例化器：根据预制体模板同步创建 GameObject 并装配组件。
     * 依赖 PrefabRegistry 和 ComponentHandlerRegistry。
     */
    @Bean
    public PrefabInstantiator prefabInstantiator(PrefabRegistry prefabRegistry,
                                                 ComponentHandlerRegistry componentHandlerRegistry) {
        return new PrefabInstantiator(prefabRegistry, componentHandlerRegistry);
    }
}