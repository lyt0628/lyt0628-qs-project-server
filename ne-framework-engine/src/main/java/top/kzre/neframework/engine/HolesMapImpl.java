package top.kzre.neframework.engine;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 孔洞数据实现类，数据采用行主序存储。
 * true 表示该位置为孔洞（无地面），false 表示有地面。
 */
@NoArgsConstructor
@AllArgsConstructor
@Data
public class HolesMapImpl implements HolesMap {
    private int resolution;
    private boolean[] data; // 行主序，长度 resolution * resolution

    @Override
    public boolean getHole(int x, int y) {
        // 边界限制
        if (x < 0) x = 0;
        if (y < 0) y = 0;
        if (x >= resolution) x = resolution - 1;
        if (y >= resolution) y = resolution - 1;
        return data[y * resolution + x];
    }

    /**
     * 方便外部直接获取整个布尔数组（用于批量操作）
     */
    public boolean[][] getData2D() {
        boolean[][] result = new boolean[resolution][resolution];
        for (int y = 0; y < resolution; y++) {
            System.arraycopy(data, y * resolution, result[y], 0, resolution);
        }
        return result;
    }
}