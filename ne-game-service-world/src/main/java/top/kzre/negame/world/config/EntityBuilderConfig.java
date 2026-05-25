package top.kzre.negame.world.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import top.kzre.negame.world.builder.EntityBuilderDispatcher;
import top.kzre.negame.world.builder.GenericCharacterEntityBuilder;
import top.kzre.negame.world.builder.PrefabEntityBuilder;
import top.kzre.negame.world.prefab.PrefabInstantiator;

@Configuration
public class EntityBuilderConfig {

    private final PrefabEntityBuilder prefabEntityBuilder;
    private final GenericCharacterEntityBuilder genericCharacterEntityBuilder;
    public EntityBuilderConfig(PrefabEntityBuilder prefabEntityBuilder, GenericCharacterEntityBuilder genericCharacterEntityBuilder) {
        this.prefabEntityBuilder = prefabEntityBuilder;
        this.genericCharacterEntityBuilder = genericCharacterEntityBuilder;
    }


    @Bean
    public EntityBuilderDispatcher entityBuilderDispatcher() {
        // 将 PrefabEntityBuilder 设置为默认构建器
        EntityBuilderDispatcher dispatcher = new EntityBuilderDispatcher(prefabEntityBuilder);

        // 可注册专用 Builder，覆盖默认行为
         dispatcher.register("PLAYER", genericCharacterEntityBuilder);

        return dispatcher;
    }
}