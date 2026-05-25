package icu.lyt0628.image;

public class ColorRGB8Bit implements Color {

    // 存储格式: 0x00RRGGBB (低24位有效)
    private final int data;

    public ColorRGB8Bit(int data) {
        this.data = data & 0x00FFFFFF; // 屏蔽高8位
    }

    /**
     * 从 8 位整型分量创建颜色
     *
     * @param r 红色 (0-255)
     * @param g 绿色 (0-255)
     * @param b 蓝色 (0-255)
     */
    public static ColorRGB8Bit fromRGB(int r, int g, int b) {
        r = clamp(r);
        g = clamp(g);
        b = clamp(b);
        return new ColorRGB8Bit((r << 16) | (g << 8) | b);
    }

    // 确保分量在 0-255 范围内
    private static int clamp(int value) {
        return Math.max(0, Math.min(255, value));
    }

    @Override
    public boolean hasChannel(Channel ch) {
        // RGB 格式不支持 Alpha 通道
        return ch != Channel.A;
    }

    /**
     * 归一化红色通道值 (范围: 0.0-1.0)
     */
    @Override
    public float r() {
        return ((data >> 16) & 0xFF) / 255.0f;
    }

    /**
     * 归一化绿色通道值 (范围: 0.0-1.0)
     */
    @Override
    public float g() {
        return ((data >> 8) & 0xFF) / 255.0f;
    }

    //----------- 工具方法 -----------//

    /**
     * 归一化蓝色通道值 (范围: 0.0-1.0)
     */
    @Override
    public float b() {
        return (data & 0xFF) / 255.0f;
    }

    /**
     * 归一化透明度值 (固定为1.0表示不透明)
     */
    @Override
    public float a() {
        return 1.0f; // 无 Alpha 通道，默认不透明
    }

    /**
     * 转换为 32 位 ARGB 整型 (Alpha=0xFF)
     */
    public int toARGB() {
        return 0xFF000000 | data;
    }
}
