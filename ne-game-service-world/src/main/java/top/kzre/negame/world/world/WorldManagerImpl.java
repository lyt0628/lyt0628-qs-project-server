package top.kzre.negame.world.world;

import icu.lyt0628.image.Image;
import icu.lyt0628.image.ImageFormat;
import icu.lyt0628.image.ImageReader;
import icu.lyt0628.image.ImageReaderFactory;
import icu.lyt0628.physics.api.PhysicWorld;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import top.kzre.neframework.engine.*;
import top.kzre.negame.world.config.WorldConfig;

import java.io.IOException;
import java.io.InputStream;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
public class WorldManagerImpl implements WorldManager {

    private final ConcurrentHashMap<String, WorldInstance> worlds = new ConcurrentHashMap<>();
    private final WorldConfig config;
    private final ObjectProvider<PhysicWorld> physicWorldProvider;   // prototype 提供者
    private final ImageReaderFactory imageReaderFactory;

    public WorldManagerImpl(WorldConfig config,
                            ObjectProvider<PhysicWorld> physicWorldProvider,
                            ImageReaderFactory imageReaderFactory) {
        this.config = config;
        this.physicWorldProvider = physicWorldProvider;
        this.imageReaderFactory = imageReaderFactory;
    }

    @Override
    public String createWorld(String ownerId) {
        String worldId = UUID.randomUUID().toString();
        PhysicWorld physicWorld = physicWorldProvider.getIfUnique();
        GameWorldImpl gameWorld = new GameWorldImpl(physicWorld, config.getGravity());
        gameWorld.setWorldId(worldId);

        // 初始化地形（从 classpath 加载高度图）
        initTerrain(gameWorld);

        WorldInstance instance = new WorldInstance(gameWorld, config.getTimeStep());
        worlds.put(worldId, instance);
        instance.startUpdateLoop();
        return worldId;
    }

    private void initTerrain(GameWorld gameWorld) {
        // 从 classpath 读取 terrain.raw
        Resource resource = new ClassPathResource("terrain.raw");
        try (InputStream is = resource.getInputStream()) {
            ImageReader reader = imageReaderFactory.create(ImageFormat.RAW_PC_16);
            Image image = reader.read(is, 513, 513);
            float[] mapData = new float[image.pixels().length];
            for (int i = 0; i < mapData.length; i++) {
                mapData[i] = image.pixels()[i].r();
            }
            HeightMapImpl heightMap = new HeightMapImpl(image.width(), mapData);
            TerrainDataImpl terrainData = new TerrainDataImpl(heightMap, 1000f, 1000f, 600f, 1024);

            // 创建地形实体
            GameObject terrain = gameWorld.createGameObject();
            Terrain terrainComp = new Terrain();  // 假设 Terrain 已改造为非组件类
            terrainComp.setTerrainData(terrainData);
            terrain.addComponent(terrainComp);
            terrain.start();
        } catch (IOException e) {
            log.error("Failed to load terrain", e);
        }
    }

    @Override
    public WorldInstance getWorld(String worldId) {
        return worlds.get(worldId);
    }

    @Override
    public void destroyWorld(String worldId) {
        WorldInstance removed = worlds.remove(worldId);
        if (removed != null) {
            removed.destroy();
        }
    }
}