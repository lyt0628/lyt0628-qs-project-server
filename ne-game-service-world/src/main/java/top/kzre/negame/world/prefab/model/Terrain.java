package top.kzre.negame.world.prefab.model;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class Terrain extends BehaviourModel {
    /**
     * 高度图的地址
     */
    private String heightMap;
    private float terrainWidth;
    private float terrainLength;
    private float terrainHeight;
    private int meshResolution;

    @Override
    public BehaviourType getType() {
        return BehaviourType.TERRAIN;
    }
}