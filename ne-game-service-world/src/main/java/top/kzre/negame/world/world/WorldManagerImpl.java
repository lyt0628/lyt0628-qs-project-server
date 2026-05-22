package top.kzre.negame.world.world;

import icu.lyt0628.image.Image;
import icu.lyt0628.physics.api.PhysicWorld;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import top.kzre.neframework.engine.*;
import top.kzre.neframework.resource.ResourceManager;
import top.kzre.negame.world.config.AoiConfig;
import top.kzre.negame.world.config.WorldConfig;
import top.kzre.negame.world.spawn.PlayerSpawnSource;
import top.kzre.negame.world.spawn.SpawnSource;
import top.kzre.negame.world.system.debug.DebugSystem;
import top.kzre.negame.world.system.move.MoveSystem;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
public class WorldManagerImpl implements WorldManager {

    private final ConcurrentHashMap<String, WorldInstanceImpl> worlds = new ConcurrentHashMap<>();
    private final WorldConfig config;
    private final ObjectProvider<PhysicWorld> physicWorldProvider;
    private final ObjectProvider<WorldInstanceBuilder> builderProvider;   // 原型建造者提供者

    private final SpawnSource[] baseSpawnSources;  // 基础生成源（怪物、剧情等）

    public WorldManagerImpl(WorldConfig config,
                            ObjectProvider<PhysicWorld> physicWorldProvider,
                             ObjectProvider<WorldInstanceBuilder> builderProvider,

                            SpawnSource... baseSpawnSources) {
        this.config = config;
        this.physicWorldProvider = physicWorldProvider;
        this.builderProvider = builderProvider;


        this.baseSpawnSources = baseSpawnSources;
    }

    @Override
    public String createWorld(String ownerId) {
        log.info(">>> WorldManager.createWorld ownerId={}", ownerId);

        PhysicWorld physicWorld = physicWorldProvider.getIfUnique();
        GameWorldImpl gameWorld = new GameWorldImpl(physicWorld, config.getGravity());
        gameWorld.setWorldId(UUID.randomUUID().toString());
        log.info("WorldManager.createWorld: worldId={}", gameWorld.getWorldId());

        // 创建业务组件（外部创建，但内部细节由 WorldInstance 管理）
        PlayerSpawnSource playerSpawnSource = new PlayerSpawnSource();

        // 使用建造者
        WorldInstanceBuilder builder = builderProvider.getObject();   // 获取新的原型实例
        WorldInstanceImpl instance = builder
                .gameWorld(gameWorld)
                .timeStepMs(config.getTimeStep())
                .ownerId(ownerId)
                .playerSpawnSource(playerSpawnSource)
                .baseSpawnSources(baseSpawnSources)
                .build();

        log.info("WorldManager.createWorld: WorldInstance built");

        instance.getSystemManager().registerSystem(new DebugSystem());
        instance.getSystemManager().registerSystem(new MoveSystem());

        initTerrain(gameWorld);

        worlds.put(gameWorld.getWorldId(), instance);
        instance.startUpdateLoop();

        log.info("<<< WorldManager.createWorld: worldId={} started", gameWorld.getWorldId());
        return gameWorld.getWorldId();
    }

    private void initTerrain(GameWorld gameWorld) {
        final float terrainWidth = 1000f;
        final float terrainLength = 1000f;
        final float terrainHeight = 600f;
        final int meshResolution = 1024;

        Image image = ResourceManager.load("terrain.raw", Image.class).block();
        if (image == null) {
            log.error("Failed to load terrain heightmap via ResourceManager");
            return;
        }

        float[] mapData = new float[image.pixels().length];
        for (int i = 0; i < mapData.length; i++) {
            mapData[i] = image.pixels()[i].r();
        }

        HeightMapImpl heightMap = new HeightMapImpl(image.width(), mapData);
        TerrainDataImpl terrainData = new TerrainDataImpl(heightMap,
                terrainWidth, terrainLength, terrainHeight, meshResolution);

        GameObject terrain = gameWorld.createGameObject();
        Terrain terrainComp = new Terrain();
        terrainComp.setTerrainData(terrainData);
        terrain.addComponent(terrainComp);
        terrain.start();
    }

    @Override
    public WorldInstanceImpl getWorld(String worldId) {
        return worlds.get(worldId);
    }

    @Override
    public void destroyWorld(String worldId) {
        WorldInstanceImpl removed = worlds.remove(worldId);
        if (removed != null) {
            removed.destroy();
        }else {
            log.warn("try to destroy a world that already destroyed. worldId={}", worldId);
        }
    }
}