package top.kzre.neframework.engine;

/**
 * 孔洞数据接口，与 HeightMap 类似，存储地形的孔洞信息。
 * true 表示有地面，false 表示孔洞（无碰撞/无渲染）。
 */

public interface HolesMap {
    /**
     * 孔洞纹理的分辨率（假设为正方形，与高度图分辨率一致）。
     */
    int getResolution();

    /**
     * 获取指定像素位置的孔洞值。
     *
     * @param x 列索引（0 ~ resolution-1）
     * @param y 行索引（0 ~ resolution-1）
     * @return true=有地面， false=孔洞
     */
    boolean getHole(int x, int y);

    /**
     * 获取原始数据（可选，用于批量操作）。
     */
    boolean[] getData();
}