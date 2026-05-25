package top.kzre.neframework.engine;

import icu.lyt0628.physics.api.PhysicWorld;
import icu.lyt0628.physics.api.TransformImpl;
import icu.lyt0628.physics.api.collision.shape.MeshModel;
import icu.lyt0628.physics.api.collision.shape.MeshModelImpl;
import icu.lyt0628.physics.api.math.Vector3;
import icu.lyt0628.physics.api.rigid.RigidBody;
import icu.lyt0628.physics.api.rigid.RigidBodyDesc;
import icu.lyt0628.physics.api.rigid.RigidBodyDescImpl;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;

/**
 * 服务端地形块，使用高度图和孔洞纹理生成物理碰撞网格。
 * 支持与 Unity Terrain 类似的挖洞 (Holes) 功能。
 * 顶点和索引生成模拟 Unity 导出的 OBJ 数据结构。
 */
@Slf4j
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
        log.info("[Terrain] start() called for object: {}", getGameObject().getId());

        // 1. 打印当前 Transform 信息
        Transform transform = getGameObject().getTransform();
        Vector3 pos = transform.getPosition();
        log.info("[Terrain] Transform position: {}", pos);
        log.info("[Terrain] Transform rotation: {}", transform.getRotation());
        log.info("[Terrain] Transform scale: {}", transform.getScale());

        // 2. 打印地形数据基本信息
        if (terrainData != null) {
            log.info("[Terrain] TerrainData info: width={}, length={}, height={}",
                    terrainData.getTerrainWidth(), terrainData.getTerrainLength(), terrainData.getTerrainHeight());
            HeightMap heightMap = terrainData.getHeightMap();
            if (heightMap != null) {
                log.info("[Terrain] HeightMap resolution: {}", heightMap.getResolution());
            } else {
                log.warn("[Terrain] HeightMap is null!");
            }
        } else {
            log.error("[Terrain] TerrainData is null!");
        }

        initTerrainRigid();

        // 3. 刚体创建后，打印刚体位置
        if (terrainRigid != null) {
            var rigidTransform = terrainRigid.getTransform();
            log.info("[Terrain] RigidBody transform: position={}, rotation={}",
                    rigidTransform.getPosition(), rigidTransform.getRotation());
        }

        // 4. 计算并输出顶点覆盖的包围盒（局部坐标），便于对比世界坐标
        if (vertices != null && vertices.length > 0) {
            Vector3 min = new Vector3(Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE);
            Vector3 max = new Vector3(-Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE);
            for (Vector3 v : vertices) {
                min.x = Math.min(min.x, v.x);
                min.y = Math.min(min.y, v.y);
                min.z = Math.min(min.z, v.z);
                max.x = Math.max(max.x, v.x);
                max.y = Math.max(max.y, v.y);
                max.z = Math.max(max.z, v.z);
            }
            log.info("[Terrain] Local mesh bounds: min={}, max={}", min, max);
        }
    }

    @Override
    public void enable() {
        log.info("[Terrain] enable() called for object: {}", getGameObject().getId());
        if (terrainRigid == null) {
            initTerrainRigid();
        }
        GameWorld world = getGameObject().getWorld();
        PhysicWorld physicWorld = world.getWorld();
        physicWorld.addRigidBody(terrainRigid);
        log.info("[Terrain] enable() - rigidBody added for object: {}", getGameObject().getId());
    }

    @Override
    public void disable() {
        log.info("[Terrain] disable() called for object: {}", getGameObject().getId());
        GameWorld world = getGameObject().getWorld();
        PhysicWorld physicWorld = world.getWorld();
        if (physicWorld != null) {
            physicWorld.removeRigidBody(terrainRigid);
            log.info("[Terrain] disable() - rigidBody removed for object: {}", getGameObject().getId());
        }
    }

    @Override
    public void onDestroy() {
        log.info("[Terrain] onDestroy() called for object: {}", getGameObject().getId());
        GameWorld world = getGameObject().getWorld();
        PhysicWorld physicWorld = world.getWorld();
        if (physicWorld != null && terrainRigid != null) {
            physicWorld.removeRigidBody(terrainRigid);
            log.info("[Terrain] onDestroy() - rigidBody removed for object: {}", getGameObject().getId());
        }
        vertices = null;
        indices = null;
    }

    private void initTerrainRigid() {
        GameWorld world = getGameObject().getWorld();
        PhysicWorld physicWorld = world.getWorld();
        if (physicWorld == null) {
            log.error("[Terrain] PhysicWorld is null, cannot create terrain rigid body for object: {}", getGameObject().getId());
            return;
        }

        log.info("[Terrain] Building mesh model for object: {}", getGameObject().getId());
        MeshModel meshModel = constructMeshModel();
        log.info("[Terrain] Mesh model built: vertices={}, indices={}",
                meshModel.getVertices().length, meshModel.getIndices().length);

        RigidBodyDesc rigidBodyDesc = new RigidBodyDescImpl(
                meshModel,
                new TransformImpl(),
                0f, 0f, 0f,
                getGameObject(),
                1, -1
        );
        terrainRigid = physicWorld.createRigidBody(rigidBodyDesc, false);
        log.info("[Terrain] Rigid body created for object: {}", getGameObject().getId());
    }

    /**
     * 构建完整的物理网格模型（顶点 + 三角形索引）。
     */
    public MeshModel constructMeshModel() {
        if (terrainData == null) {
            log.error("[Terrain] terrainData is null when constructing mesh for object: {}", getGameObject().getId());
            throw new NullPointerException("terrainData");
        }
        log.debug("[Terrain] Constructing vertices...");
        vertices = constructVertices();
        log.debug("[Terrain] Vertices constructed: count={}", vertices.length);
        log.debug("[Terrain] Constructing indices...");
        indices = constructIndices();
        log.debug("[Terrain] Indices constructed: count={}", indices.length);
        return new MeshModelImpl(vertices, indices);
    }

    /**
     * 生成与 Unity 地形网格一致的顶点数组。
     */
    private Vector3[] constructVertices() {
        HeightMap heightMap = terrainData.getHeightMap();
        int heightmapResolution = heightMap.getResolution();
        int meshResolution = terrainData.getMeshResolution();
        float terrainWidth = terrainData.getTerrainWidth();
        float terrainLength = terrainData.getTerrainLength();
        float terrainHeight = terrainData.getTerrainHeight();

        int step = Math.max(1, (int) Math.ceil((heightmapResolution - 1) / (float) (meshResolution - 1)));
        int usedResolution = 1 + (heightmapResolution - 1) / step;

        log.debug("[Terrain] constructVertices: heightmapRes={}, meshRes={}, step={}, usedRes={}, size={}x{}",
                heightmapResolution, meshResolution, step, usedResolution, terrainWidth, terrainLength);

        Vector3[] verts = new Vector3[usedResolution * usedResolution];

        for (int z = 0, gridZ = 0; z < heightmapResolution; z += step, gridZ++) {
            float v = z / (float) (heightmapResolution - 1);
            float posZ = v * terrainLength;
            for (int x = 0, gridX = 0; x < heightmapResolution; x += step, gridX++) {
                float u = x / (float) (heightmapResolution - 1);
                float posX = u * terrainWidth;
                float posY = getHeightByHeightMapPos(z, x) * terrainHeight;
                verts[gridZ * usedResolution + gridX] = new Vector3(posX, posY, posZ);
            }
        }
        log.debug("[Terrain] constructVertices: min/max height: {} / {}",
                getMinHeight(verts), getMaxHeight(verts));
        return verts;
    }

    /**
     * 生成三角形索引，考虑孔洞数据。
     */
    private int[] constructIndices() {
        HeightMap heightMap = terrainData.getHeightMap();
        int heightmapResolution = heightMap.getResolution();
        int meshResolution = terrainData.getMeshResolution();

        int step = Math.max(1, (int) Math.ceil((heightmapResolution - 1) / (float) (meshResolution - 1)));
        int usedResolution = 1 + (heightmapResolution - 1) / step;

        HolesMap holesMap = terrainData.getHolesMap();
        boolean[] holes = (holesMap != null) ? holesMap.getData() : null;

        boolean[] isGround = null;
        int holesCount = 0;
        if (holes != null) {
            isGround = new boolean[usedResolution * usedResolution];
            for (int z = 0, gridZ = 0; z < heightmapResolution; z += step, gridZ++) {
                for (int x = 0, gridX = 0; x < heightmapResolution; x += step, gridX++) {
                    boolean hole = false;
                    try {
                        hole = holesMap.getHole(x, z);
                    } catch (Exception e) {
                        log.error("[Terrain] Error reading hole at ({}, {}): {}", x, z, e.getMessage());
                    }
                    isGround[gridZ * usedResolution + gridX] = !hole;
                    if (hole) holesCount++;
                }
            }
            log.debug("[Terrain] Holes data present: total vertices={}, holes={}, ground={}",
                    usedResolution * usedResolution, holesCount, usedResolution * usedResolution - holesCount);
        }

        List<Integer> indexList = new ArrayList<>();

        for (int z = 0; z < usedResolution - 1; z++) {
            for (int x = 0; x < usedResolution - 1; x++) {
                int topLeft     = z * usedResolution + x;
                int topRight    = topLeft + 1;
                int bottomLeft  = (z + 1) * usedResolution + x;
                int bottomRight = bottomLeft + 1;

                if (holes == null) {
                    indexList.add(topLeft);
                    indexList.add(bottomLeft);
                    indexList.add(topRight);
                    indexList.add(topRight);
                    indexList.add(bottomLeft);
                    indexList.add(bottomRight);
                } else {
                    boolean gTL = isGround[topLeft];
                    boolean gTR = isGround[topRight];
                    boolean gBL = isGround[bottomLeft];
                    boolean gBR = isGround[bottomRight];

                    if (gTL && gBL && gTR) {
                        indexList.add(topLeft);
                        indexList.add(bottomLeft);
                        indexList.add(topRight);
                    }
                    if (gTR && gBL && gBR) {
                        indexList.add(topRight);
                        indexList.add(bottomLeft);
                        indexList.add(bottomRight);
                    }
                }
            }
        }

        int[] idxArray = new int[indexList.size()];
        for (int i = 0; i < idxArray.length; i++) {
            idxArray[i] = indexList.get(i);
        }
        log.debug("[Terrain] constructIndices: total indices={}, triangles={}", idxArray.length, idxArray.length / 3);
        return idxArray;
    }

    // 辅助方法：计算顶点数组的最小/最大高度
    private float getMinHeight(Vector3[] verts) {
        float min = Float.MAX_VALUE;
        for (Vector3 v : verts) {
            if (v.getY() < min) min = v.getY();
        }
        return min;
    }

    private float getMaxHeight(Vector3[] verts) {
        float max = -Float.MAX_VALUE;
        for (Vector3 v : verts) {
            if (v.getY() > max) max = v.getY();
        }
        return max;
    }

    /**
     * 查询地形上指定本地坐标的高度。
     */
    public float getHeight(float localX, float localZ) {
        if (terrainData == null) {
            log.warn("[Terrain] getHeight called but terrainData is null");
            return 0f;
        }
        if (localX < 0 || localX > terrainData.getTerrainWidth() ||
                localZ < 0 || localZ > terrainData.getTerrainLength()) {
            log.trace("[Terrain] getHeight out of bounds: ({}, {})", localX, localZ);
            return 0f;
        }

        HeightMap heightMap = terrainData.getHeightMap();
        int resolution = heightMap.getResolution();
        float u = localX / terrainData.getTerrainWidth() * (resolution - 1);
        float v = localZ / terrainData.getTerrainLength() * (resolution - 1);
        float height = getHeightByHeightMapPos(v, u);
        log.trace("[Terrain] getHeight at ({}, {}): raw=({}, {}), height={}", localX, localZ, u, v, height);
        return height;
    }

    /**
     * 查询某点是否在孔洞内。
     */
    public boolean isHole(float localX, float localZ) {
        if (terrainData == null || terrainData.getHolesMap() == null) {
            return false;
        }
        HolesMap holesMap = terrainData.getHolesMap();
        int resolution = holesMap.getResolution();

        float u = localX / terrainData.getTerrainWidth() * (resolution - 1);
        float v = localZ / terrainData.getTerrainLength() * (resolution - 1);

        int x = Math.round(u);
        int y = Math.round(v);
        x = Math.max(0, Math.min(resolution - 1, x));
        y = Math.max(0, Math.min(resolution - 1, y));

        boolean hole = holesMap.getHole(x, y);
        log.trace("[Terrain] isHole at ({}, {}): grid=({}, {}), hole={}", localX, localZ, x, y, hole);
        return hole;
    }

    private float getHeightByHeightMapPos(float row, float col) {
        HeightMap heightMap = terrainData.getHeightMap();
        int resolution = heightMap.getResolution();

        int u0 = (int) Math.floor(col);
        int v0 = (int) Math.floor(row);
        int u1 = Math.min(u0 + 1, resolution - 1);
        int v1 = Math.min(v0 + 1, resolution - 1);

        float h00 = heightMap.getHeight(v0, u0);
        float h01 = heightMap.getHeight(v1, u0);
        float h10 = heightMap.getHeight(v0, u1);
        float h11 = heightMap.getHeight(v1, u1);

        float sx = col - u0;
        float sz = row - v0;

        float h0 = h00 * (1 - sx) + h10 * sx;
        float h1 = h01 * (1 - sx) + h11 * sx;
        return h0 * (1 - sz) + h1 * sz;
    }
}