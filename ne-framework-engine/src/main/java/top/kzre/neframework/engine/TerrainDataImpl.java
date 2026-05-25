package top.kzre.neframework.engine;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * TODO 不要使用接口，直接使用具体类
 */
@AllArgsConstructor
@Data
public class TerrainDataImpl implements TerrainData {
    /**
     * 高度图数据
     */
    private HeightMap heightMap;
    private HolesMap holesMap;
    private float terrainWidth;
    private float terrainLength;
    private float terrainHeight;
    /**
     * 地形网格的分辨率，决定了生成网格的精细程度
     */
    private int meshResolution;

}
