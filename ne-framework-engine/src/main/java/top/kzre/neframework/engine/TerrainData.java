package top.kzre.neframework.engine;

/**
 * 服务器的地形实体类， Unity 地形没有开源，想要保持服务器和客户端的一致的话
 * 必须使用自己的地形实现
 */
public interface TerrainData {
    HeightMap getHeightMap();

    float getTerrainHeight();

    float getTerrainWidth();

    float getTerrainLength();

    int getMeshResolution();

    /**
     * 新增：孔洞数据，可为 null，表示无孔洞（全地面）。
     */
    HolesMap getHolesMap();
}
