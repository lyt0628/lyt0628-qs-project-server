package icu.lyt0628.image;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

public class RAWPC16ImageReader implements ImageReader {
    private static final int BYTES_PER_PIXEL = 2;
    private final ByteOrder byteOrder;

    // 默认小端序 (PC常见格式)
    public RAWPC16ImageReader() {
        this(ByteOrder.LITTLE_ENDIAN);
    }

    public RAWPC16ImageReader(ByteOrder byteOrder) {
        this.byteOrder = byteOrder;
    }

    //----------- 核心接口实现 -----------//

    @Override
    public Image read(String path) {
        throw new UnsupportedOperationException("必须指定图像宽高");
    }
    @Override
    public Image read(InputStream is, int width, int height) {
        validateDimensions(width, height);
        try {
            byte[] allBytes = is.readAllBytes();
            validateByteArray(allBytes, width, height);
            return processBytes(allBytes, width, height);
        } catch (IOException e) {
            throw new ImageReadException("读取输入流失败", e);
        }
    }
    @Override
    public Image read(String path, int width, int height) {
        validateDimensions(width, height);
        File file = new File(path);

        // 校验文件大小
        long expectedSize = (long) width * height * BYTES_PER_PIXEL;
        if (file.length() != expectedSize) {
            throw new ImageReadException(String.format(
                    "文件尺寸不匹配，期望:%d字节 实际:%d字节",
                    expectedSize, file.length()
            ));
        }

        try (FileInputStream fis = new FileInputStream(file)) {
            return processStream(fis, width, height);
        } catch (IOException e) {
            throw new ImageReadException("文件读取失败: " + path, e);
        }
    }

    @Override
    public Image read(byte[] bytes, int width, int height) {
        validateDimensions(width, height);
        validateByteArray(bytes, width, height);
        return processBytes(bytes, width, height);
    }

    //----------- 核心解析逻辑 -----------//

    private Image processStream(InputStream is, int width, int height) throws IOException {
        byte[] allBytes = is.readAllBytes();
        return processBytes(allBytes, width, height);
    }

    private Image processBytes(byte[] bytes, int width, int height) {
        ByteBuffer buffer = ByteBuffer.wrap(bytes)
                            .order(byteOrder);

        Color[] pixels = new Color[width * height];
        for (int i = 0; i < pixels.length; i++) {
            // 读取16位无符号整数
            int rawValue = buffer.getShort() & 0xFFFF;

            // 转换为8位灰度 (可选线性映射模式)
//            int gray8 = convert16to8(rawValue);

            pixels[i] = ColorRGB16Bit.fromRGB(rawValue, rawValue, rawValue);
        }
        return new DefaultImage(width, height, pixels);
    }

    //----------- 校验与工具方法 -----------//

    private void validateDimensions(int width, int height) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("无效尺寸: " + width + "x" + height);
        }
    }

    private void validateByteArray(byte[] bytes, int width, int height) {
        int expected = width * height * BYTES_PER_PIXEL;
        if (bytes.length < expected) {
            throw new IllegalArgumentException(String.format(
                    "字节数组长度不足，需要至少%d字节 (当前:%d)",
                    expected, bytes.length
            ));
        }
    }

    /**
     * 16位转8位策略 (默认取高8位)
     * 可重写此方法实现线性映射: return (int)(rawValue / 65535.0 * 255 + 0.5);
     */
    protected int convert16to8(int raw16bitValue) {
        return (raw16bitValue >> 8) & 0xFF;
    }

    //----------- 自定义异常 -----------//

    public static class ImageReadException extends RuntimeException {
        public ImageReadException(String message, Throwable cause) {
            super(message + "\n" + cause.getLocalizedMessage(), cause);
        }

        public ImageReadException(String message) {
            super(message);
        }
    }
}
