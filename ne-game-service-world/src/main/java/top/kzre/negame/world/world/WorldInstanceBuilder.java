package top.kzre.negame.world.world;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import top.kzre.neframework.engine.GameWorld;
import top.kzre.negame.world.builder.EntityBuilder;
import top.kzre.negame.world.config.AoiConfig;
import top.kzre.negame.world.config.BeanQualifiers;
import top.kzre.negame.world.ecs.ComponentTypeRegistry;
import top.kzre.negame.world.spawn.PlayerSpawnSource;
import top.kzre.negame.world.spawn.SpawnSource;

@Component
@Scope("prototype")
public class WorldInstanceBuilder {

    private final AoiConfig aoiConfig;
    private final ComponentTypeRegistry componentTypeRegistry;
    private final EntityBuilder entityBuilder;

    private GameWorld gameWorld;
    private long timeStepMs;
    private String ownerId;
    private PlayerSpawnSource playerSpawnSource;
    private SpawnSource[] baseSpawnSources;

    public WorldInstanceBuilder(AoiConfig aoiConfig,
                                ComponentTypeRegistry componentTypeRegistry,
                                @Qualifier(BeanQualifiers.ENTITY_BUILDER_DISPATCHER) EntityBuilder entityBuilder) {
        this.aoiConfig = aoiConfig;
        this.componentTypeRegistry = componentTypeRegistry;
        this.entityBuilder = entityBuilder;
    }

    public WorldInstanceBuilder gameWorld(GameWorld gameWorld) {
        this.gameWorld = gameWorld;
        return this;
    }

    public WorldInstanceBuilder timeStepMs(long ms) {
        this.timeStepMs = ms;
        return this;
    }

    public WorldInstanceBuilder ownerId(String ownerId) {
        this.ownerId = ownerId;
        return this;
    }

    public WorldInstanceBuilder playerSpawnSource(PlayerSpawnSource source) {
        this.playerSpawnSource = source;
        return this;
    }

    public WorldInstanceBuilder baseSpawnSources(SpawnSource... sources) {
        this.baseSpawnSources = sources;
        return this;
    }

    public WorldInstanceImpl build() {
        boolean aoiEnabled = aoiConfig != null && aoiConfig.isEnabled();
        float aoiRadius = aoiConfig != null ? aoiConfig.getRadius() : 0f;
        long aoiIntervalMs = aoiConfig != null ? aoiConfig.getIntervalMs() : 200;
        return new WorldInstanceImpl(
                gameWorld,
                timeStepMs,
                entityBuilder,
                ownerId,
                playerSpawnSource,
                aoiEnabled,
                aoiRadius,
                componentTypeRegistry,
                aoiIntervalMs,
                baseSpawnSources
        );
    }
}