package icu.lyt0628.qs.core.world.terrain.model;

/**
 * 服务器的地形实体类， Unity 地形没有开源，想要保持服务器和客户端的一致的话
 * 必须使用自己的地形实现
 */
public interface TerrainData {
    /**
     * 高度图数据
     */
    HeightMap getHeightMap();

    /**
     * 地形的高度上限，下限固定为 0
     */
    float getTerrainHeight();

    /**
     * 整个地图块的宽度(x轴方向)
     */
    float getTerrainWidth();
    /**
     * 整个地图块的长度(z轴方向，左手坐标系的正方向，指向窗口内部)
     */
    float getTerrainLength();
    int getMeshResolution();
}
