package icu.lyt0628.qs.engine;

import icu.lyt0628.physics.api.PhysicWorld;
import icu.lyt0628.physics.api.TransformImpl;
import icu.lyt0628.physics.api.collision.shape.MeshModel;
import icu.lyt0628.physics.api.collision.shape.MeshModelImpl;
import icu.lyt0628.physics.api.math.Vector3;
import icu.lyt0628.physics.api.math.Vector3Impl;
import icu.lyt0628.physics.api.rigid.RigidBody;
import icu.lyt0628.physics.api.rigid.RigidBodyDesc;
import icu.lyt0628.physics.api.rigid.RigidBodyDescImpl;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 一个地图块,客户端也自定义地形的话代价太高了，
 * 暂时，先建模服务端的地形
 * 负责维护地形数据，从地形数据中生成地形。
 * 尽可能和 Unity 近似就好，从简单到复杂，
 * 先尝试简单的双线性插值
 */
@Slf4j
@Component
public class Terrain extends ObjectBehaviourBase {
    @Getter
    private Vector3[] vertices;
    @Getter
    private int[] indices;

    @Setter
    @Getter
    private TerrainData terrainData;

    private RigidBody terrainRigid;


    @Override
    public void start() {
        initTerrainRigid();
    }

    @Override
    public void enable() {
        if (terrainRigid == null) {
            initTerrainRigid();
        }
        GameWorld world = getGameObject().getWorld();
        PhysicWorld physicWorld = world.getWorld();
        physicWorld.addRigidBody(terrainRigid);
    }

    @Override
    public void disable() {
        GameWorld world = getGameObject().getWorld();
        PhysicWorld physicWorld = world.getWorld();
        physicWorld.removeRigidBody(terrainRigid);
    }

    @Override
    public void onDestroy() {
        GameWorld world = getGameObject().getWorld();
        PhysicWorld physicWorld = world.getWorld();
        if(physicWorld != null && terrainRigid != null){
            physicWorld.removeRigidBody(terrainRigid);
        }
        if(vertices != null){
            vertices = null;
        }
        if(indices != null){
            indices = null;
        }
    }

    private void initTerrainRigid() {
        GameWorld world = getGameObject().getWorld();
        PhysicWorld physicWorld = world.getWorld();
        MeshModel meshModel = constructMeshModel();
        RigidBodyDesc rigidBodyDesc = new RigidBodyDescImpl(meshModel,
                new TransformImpl(),
                0f, 0f, 0f, getGameObject(), 1, -1);
        terrainRigid = physicWorld.createRigidBody(rigidBodyDesc, false);
    }

    /**
     * 构建MeshModel，顶点和三角形索引与Unity导出的OBJ一致
     */
    public MeshModel constructMeshModel() {
        if (terrainData == null) {
            throw new NullPointerException("terrainData");
        }
        vertices = constructVertices();
        indices = constructIndices();
        return new MeshModelImpl(vertices, indices);
    }

    /**
     * 生成与Unity地形导出一致的顶点数据
     * meshResolution 表示每边顶点数，顶点均匀分布在[0, width] x [0, length]区间
     * 顶点高度直接采样高度图，不做插值
     */
    private Vector3[] constructVertices() {
        if (terrainData == null) {
            throw new NullPointerException();
        }

        int meshResolution = terrainData.getMeshResolution();
        float terrainWidth = terrainData.getTerrainWidth();
        float terrainLength = terrainData.getTerrainLength();
        float terrainHeight = terrainData.getTerrainHeight();

        HeightMap heightMap = terrainData.getHeightMap();
        int heightmapResolution = heightMap.getResolution();

        // Unity地形顶点数 = heightmapResolution
        // meshResolution <= heightmapResolution
        // 采样步长
        int step = Math.max(1, (int) Math.ceil((heightmapResolution - 1) / (float) (meshResolution - 1)));
        int usedResolution = 1 + (heightmapResolution - 1) / step;

        Vector3[] vertices = new Vector3[usedResolution * usedResolution];

        for (int z = 0; z < heightmapResolution; z += step) {
            float v = z / (float) (heightmapResolution - 1);
            float posZ = v * terrainLength;
            for (int x = 0; x < heightmapResolution; x += step) {
                float u = x / (float) (heightmapResolution - 1);
                float posX = u * terrainWidth;
                float posY = getHeightByHeightMapPos(z, x);
                vertices[z * heightmapResolution + x] = new Vector3Impl(posX, posY, posZ);
            }
        }
        return vertices;
    }

    /**
     * 生成与Unity地形导出一致的三角形索引
     */
    private int[] constructIndices() {
        if (terrainData == null) {
            throw new NullPointerException();
        }

        HeightMap heightMap = terrainData.getHeightMap();
        int heightmapResolution = heightMap.getResolution();
        int meshResolution = terrainData.getMeshResolution();
        int step = Math.max(1, (int) Math.ceil((heightmapResolution - 1) / (float) (meshResolution - 1)));
        int usedResolution = 1 + (heightmapResolution - 1) / step;

        return doConstructIndices(usedResolution);
    }

    private static int[] doConstructIndices(int usedResolution) {
        int[] indices = new int[usedResolution * usedResolution * 6];

        for (int z = 0; z < usedResolution - 1; z++) {
            for (int x = 0; x < usedResolution - 1; x++) {
                int topLeft = z * usedResolution + x;
                int topRight = topLeft + 1;
                int bottomLeft = (z + 1) * usedResolution + x;
                int bottomRight = bottomLeft + 1;

                // 第一三角形
                indices[usedResolution * z + x] = topLeft;
                indices[usedResolution * z + x + 1] = bottomLeft;
                indices[usedResolution * z + x + 2] = topRight;

                // 第二三角形
                indices[usedResolution * z + x + 3] = topRight;
                indices[usedResolution * z + x + 4] = bottomLeft;
                indices[usedResolution * z + x + 5] = bottomRight;
            }
        }
        return indices;
    }

    /**
     * 与Unity地形高度采样一致，localX, localZ为地形本地坐标
     */
    public float getHeight(float localX, float localZ) {
        if (terrainData == null) return 0f;
        if (localX < 0 || localX > terrainData.getTerrainWidth() ||
                localZ < 0 || localZ > terrainData.getTerrainLength()) {
            return 0f;
        }

        HeightMap heightMap = terrainData.getHeightMap();
        int resolution = heightMap.getResolution();

        // 归一化到高度图像素坐标
        float u = (terrainData.getTerrainLength() == 0) ? 0 : (localX / terrainData.getTerrainLength()) * (resolution - 1);
        float v = (terrainData.getTerrainWidth() == 0) ? 0 : (localZ / terrainData.getTerrainWidth()) * (resolution - 1);

        return getHeightByHeightMapPos(v, u);
    }

    private float getHeightByHeightMapPos(float y, float x) {
        if (terrainData == null) return 0f;

        HeightMap heightMap = terrainData.getHeightMap();
        int resolution = heightMap.getResolution();

        int u0 = (int) Math.floor(x);
        int v0 = (int) Math.floor(y);
        int u1 = Math.min(u0 + 1, resolution - 1);
        int v1 = Math.min(v0 + 1, resolution - 1);



        float i00 = heightMap.getHeight(v0, u0);
        float i01 = heightMap.getHeight(v1, u0);
        float i10 = heightMap.getHeight(v0, u1);
        float i11 = heightMap.getHeight(v1, u1);

        // 双线性插值
        float sx = x - u0;
        float sz = y - v0;

        float h0 = i00 * (1 - sx) + i10 * sx;
        float h1 = i01 * (1 - sx) + i11 * sx;
        float heightValue = h0 * (1 - sz) + h1 * sz;

        return heightValue * terrainData.getTerrainHeight();
    }
}
