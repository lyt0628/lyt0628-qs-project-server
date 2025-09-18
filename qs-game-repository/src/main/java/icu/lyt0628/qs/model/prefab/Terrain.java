package icu.lyt0628.qs.model.prefab;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 地形组件
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class Terrain extends BehaviourModel{
    private String heightMap;
    private float terrainWidth;
    private float terrainLength;
    private float terrainHeight;
    private int meshResolution;
    @Override
    public PrefabBehaviourType getType() {
        return PrefabBehaviourType.TERRAIN;
    }
}
