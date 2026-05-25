package top.kzre.negame.world.config;

import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Configuration;
import top.kzre.negame.world.constant.EcsComponentKeys;
import top.kzre.negame.world.ecs.ComponentTypeRegistry;

@Configuration
public class EcsConfig {
    private final ComponentTypeRegistry registry;

    public EcsConfig(ComponentTypeRegistry registry) {
        this.registry = registry;
    }

    @PostConstruct
    public void init() {
        registry.register(EcsComponentKeys.DEBUG_TAG);
        registry.register(EcsComponentKeys.DEBUG_MESSAGE);
        registry.register(EcsComponentKeys.PLAYER_MOVE_INTENT);
    }
}
