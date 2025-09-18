package icu.lyt0628.qs.core.world.terrain.model;

/**
 * 高度图数据实体
 */
public interface HeightMap {
    /**
     * 要求地形网格一定是 正方形，宽度高度都等于分辨率
     */
    int getResolution();
    float[] getData();

    /**
     * 双线性插值获取像素值
     */
    float getHeight(int y, int x);
}

