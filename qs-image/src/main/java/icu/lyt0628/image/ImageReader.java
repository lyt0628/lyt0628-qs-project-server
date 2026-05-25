package icu.lyt0628.image;

import java.io.InputStream;

/**
 * 简单图像文件的读取程序，用于读取服务器图形模拟需要的图像配置资源。
 * 复杂的实现适配其他程序使用
 */
public interface ImageReader {
    Image read(String path);

    Image read(InputStream is, int width, int height);

    Image read(String path, int width, int height);

    Image read(byte[] bytes, int width, int height);
}
