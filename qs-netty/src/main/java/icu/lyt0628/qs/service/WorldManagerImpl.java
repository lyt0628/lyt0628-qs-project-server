package icu.lyt0628.qs.service;

import icu.lyt0628.image.Image;
import icu.lyt0628.image.ImageFormat;
import icu.lyt0628.image.ImageReader;
import icu.lyt0628.image.ImageReaderFactory;
import icu.lyt0628.qs.core.resource_manager.ResourceManager;
import icu.lyt0628.qs.core.world.GameWorld;
import icu.lyt0628.qs.core.world.GameWorldImpl;
import icu.lyt0628.qs.core.world.components.GameObject;
import icu.lyt0628.qs.core.world.terrain.Terrain;
import icu.lyt0628.qs.core.world.terrain.model.HeightMapImpl;
import icu.lyt0628.qs.core.world.terrain.model.TerrainDataImpl;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import java.util.HashMap;

@Component
public class WorldManagerImpl implements WorldManager {
    private final HashMap<String, GameWorldImpl> worlds = new HashMap<>();
    private final ApplicationContext context;
    private final ResourceManager resourceManagerImpl;
    private int worldNo;

    public WorldManagerImpl(ApplicationContext context, ResourceManager resourceManagerImpl) {
        this.context = context;
        this.resourceManagerImpl = resourceManagerImpl;
    }

    @Override
    public GameWorld createWorld() {
        GameWorldImpl world = context.getBean(GameWorldImpl.class);
        world.setWorldId(String.valueOf(worldNo++));
        worlds.put(world.getWorldId(), world);

        // TODO 地形用环境spawns产生
        initTerrain(world);

        return world;
    }

    private void initTerrain(GameWorld world) {
        // 初始化地形
        ImageReaderFactory imageReaderFactory = context.getBean(ImageReaderFactory.class);
        ImageReader rawReader = imageReaderFactory.create(ImageFormat.RAW_PC_16);
        Image image = rawReader.read("D:\\qs-server\\qs-project\\qs-netty\\src\\main\\resources\\terrain.raw", 513, 513);
        float[] mapData = new float[image.pixels().length];
        for (int i = 0; i < image.pixels().length; i++) {
            mapData[i] = image.pixels()[i].r(); // 每个通道都一样，蜕变取一个就好
        }

        // 完全的单例基础设施，使用单例或是静态类就好，而不是DI
//        resourceManagerImpl.load("terrain-texture", TerrainDataImpl.class).subscribe();


        HeightMapImpl heightMap = new HeightMapImpl(image.width(), mapData);
        TerrainDataImpl terrainData = new TerrainDataImpl(heightMap, 1000f, 1000f, 600f, 1024);


        GameObject terrain = world.createGameObject();
        Terrain terrainComp = context.getBean(Terrain.class);
        terrainComp.setTerrainData(terrainData);
        terrain.addComponent(terrainComp);
        terrain.start();

    }

    @Override
    public GameWorld getWorld(String worldId) {
        return worlds.get(worldId);
    }

    @Override
    public void destroyWorld(String worldId) {
        GameWorldImpl removed = worlds.remove(worldId);
        if(removed != null){
            removed.destroy();
        }
    }

    @Override
    public void destroyWorld(GameWorld world) {
        destroyWorld(world.getWorldId());
    }
}
