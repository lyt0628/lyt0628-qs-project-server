package icu.lyt0628.image;

public class ColorRGB16Bit implements Color {

    // 存储格式: 0xRRRR_GGGG_BBBB (高16位R, 中16位G, 低16位B)
    private final int r;
    private final int g;
    private final int b;

    /**
     * 构造函数，分量范围 0-65535
     */
    public ColorRGB16Bit(int r, int g, int b) {
        this.r = clamp(r);
        this.g = clamp(g);
        this.b = clamp(b);
    }

    /**
     * 从 packed 48位 long 构造 (高16位R, 中16位G, 低16位B)
     */
    public static ColorRGB16Bit fromPackedLong(long data) {
        int r = (int) ((data >> 32) & 0xFFFF);
        int g = (int) ((data >> 16) & 0xFFFF);
        int b = (int) (data & 0xFFFF);
        return new ColorRGB16Bit(r, g, b);
    }

    /**
     * 从 16 位整型分量创建颜色
     *
     * @param r 红色 (0-65535)
     * @param g 绿色 (0-65535)
     * @param b 蓝色 (0-65535)
     */
    public static ColorRGB16Bit fromRGB(int r, int g, int b) {
        return new ColorRGB16Bit(r, g, b);
    }

    // 确保分量在 0-65535 范围内
    private static int clamp(int value) {
        return Math.max(0, Math.min(65535, value));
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
        return r / 65535.0f;
    }

    /**
     * 归一化绿色通道值 (范围: 0.0-1.0)
     */
    @Override
    public float g() {
        return g / 65535.0f;
    }

    //----------- 工具方法 -----------//

    /**
     * 归一化蓝色通道值 (范围: 0.0-1.0)
     */
    @Override
    public float b() {
        return b / 65535.0f;
    }

    /**
     * 归一化透明度值 (固定为1.0表示不透明)
     */
    @Override
    public float a() {
        return 1.0f; // 无 Alpha 通道，默认不透明
    }

    /**
     * 转换为 48 位 packed long (高16位R, 中16位G, 低16位B)
     */
    public long toPackedLong() {
        return ((long) (r & 0xFFFF) << 32) | ((long) (g & 0xFFFF) << 16) | ((long) (b & 0xFFFF));
    }

    /**
     * 转换为 32 位 ARGB 整型 (Alpha=0xFF, 低8位分量)
     */
    public int toARGB() {
        int r8 = r >> 8;
        int g8 = g >> 8;
        int b8 = b >> 8;
        return 0xFF000000 | (r8 << 16) | (g8 << 8) | b8;
    }
}
