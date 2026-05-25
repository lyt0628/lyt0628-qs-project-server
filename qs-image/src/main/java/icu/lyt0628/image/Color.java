package icu.lyt0628.image;

public interface Color {
    boolean hasChannel(Channel ch);

    /**
     * 归一化的 R 通道
     */
    float r();

    /**
     * 归一化的 G 通道
     */
    float g();

    /**
     * 归一化的 B 通道
     */
    float b();

    /**
     * 归一化的 A 通道
     */
    float a();
}
