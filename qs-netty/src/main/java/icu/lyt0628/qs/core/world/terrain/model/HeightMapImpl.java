package icu.lyt0628.qs.core.world.terrain.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class HeightMapImpl implements HeightMap{
    private int resolution;
    private float[] data;

    @Override
    public float getHeight(int y, int x) {
        // 边界检查
        if (x < 0) x = 0;
        if (y < 0) y = 0;
        if (x >= resolution) x = resolution - 1;
        if (y >= resolution) y = resolution - 1;
        // 行主序
        return data[y * resolution + x];
    }
}
