package top.kzre.negame.world.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import top.kzre.negame.world.builder.EntityBuilderDispatcher;
import top.kzre.negame.world.builder.PrefabEntityBuilder;
import top.kzre.negame.world.prefab.PrefabInstantiator;

@Configuration
public class EntityBuilderConfig {

    @Bean
    public PrefabEntityBuilder prefabEntityBuilder(PrefabInstantiator prefabInstantiator) {
        return new PrefabEntityBuilder(prefabInstantiator);
    }

    @Bean
    public EntityBuilderDispatcher entityBuilderDispatcher(PrefabEntityBuilder prefabEntityBuilder) {
        // 将 PrefabEntityBuilder 设置为默认构建器
        EntityBuilderDispatcher dispatcher = new EntityBuilderDispatcher(prefabEntityBuilder);

        // 可注册专用 Builder，覆盖默认行为
        // dispatcher.register("PLAYER", playerEntityBuilder);

        return dispatcher;
    }
}