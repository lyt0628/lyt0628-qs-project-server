package icu.lyt0628.qs.jfbx;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.zip.DataFormatException;
import java.util.zip.Inflater;

public class FBXLoader {

    // FBX 二进制文件头（魔数）
    private static final byte[] FBX_BINARY_HEADER = {
            0x4B, 0x61, 0x79, 0x64, 0x61, 0x72, 0x61, 0x20, 0x46, 0x42, 0x58, 0x20,
            0x42, 0x69, 0x6E, 0x61, 0x72, 0x79, 0x20, 0x20, 0x00, 0x1A, 0x00
    };

    private static final int NULL_RECORD_SIZE = 13;

    // 加载FBX文件的主方法
    public static FBXFile loadFBXFile(String filePath) throws IOException, FBXFormatException {
        Path path = Paths.get(filePath);
        return loadFBXFile(path);
    }

    private static FBXFile loadFBXFile(Path path) throws IOException, FBXFormatException {
        byte[] fileData = Files.readAllBytes(path);

        return loadFBXFile(fileData);
    }

    public static FBXFile loadFBXFile(InputStream is) throws IOException, FBXFormatException {
        byte[] bytes = is.readAllBytes();
        return loadFBXFile(bytes);
    }

    private static FBXFile loadFBXFile(byte[] fileData) throws FBXFormatException, IOException {
        ByteBuffer buffer = ByteBuffer.wrap(fileData).order(ByteOrder.LITTLE_ENDIAN);

        // 验证文件头
        byte[] header = readBytes(buffer, FBX_BINARY_HEADER.length);
        if (!Arrays.equals(header, FBX_BINARY_HEADER)) {
            throw new FBXFormatException("Invalid FBX file header");
        }

        // 读取版本号
        long version = readUInt(buffer);

        // 创建根节点并读取所有子节点
        FBXNode rootNode = new FBXNode("Root", null);
        FBXNode childNode;

        while ((childNode = readNodeRecord(buffer, null)) != null) {
            rootNode.addChild(childNode);
        }

        return new FBXFile((int) version, rootNode);
    }

    // 读取节点记录
    private static FBXNode readNodeRecord(ByteBuffer buffer, FBXNode parent)
            throws IOException, FBXFormatException {

        long endOffset = readUInt(buffer);
        if (endOffset == 0) return null;

        long numProperties = readUInt(buffer);
        long propertyListLen = readUInt(buffer); // 虽然通常不使用，但读取以推进缓冲区位置

        // 读取节点名称
        int nameLength = readByte(buffer);
        String name = readString(buffer, nameLength);

        FBXNode node = new FBXNode(name, parent);

        // 读取所有属性
        for (int i = 0; i < numProperties; i++) {

            FBXDataType dataType = readDataType(buffer);
            Object data = readData(buffer, dataType);
            node.addProperty(new FBXProperty(dataType, data, node));
        }

        // 如果还有数据，读取子节点
        if (buffer.position() < endOffset) {
            // 计算实际内容结束位置（减去空记录）
            long contentEndOffset = endOffset - NULL_RECORD_SIZE;

            while (buffer.position() < contentEndOffset) {
                FBXNode child = readNodeRecord(buffer, node);
                if (child != null) {
                    node.addChild(child);
                }
            }

            // 读取并验证空记录（终止符）
            byte[] nullRecord = readBytes(buffer, NULL_RECORD_SIZE);
            for (byte b : nullRecord) {
                if (b != 0) {
                    throw new FBXFormatException("Null record contains non-zero data");
                }
            }
        }

        // 验证是否准确到达结束位置
        if (buffer.position() != endOffset) {
            throw new FBXFormatException("Node end offset mismatch: expected " +
                    endOffset + ", got " + buffer.position());
        }

        return node;
    }

    // 根据数据类型读取数据
    private static Object readData(ByteBuffer buffer, FBXDataType dataType)
            throws IOException, FBXFormatException {

        switch (dataType.getCategory()) {
            case BASIC:
                return readBasicData(buffer, dataType);
            case ARRAY:
                return readArrayData(buffer, dataType);
            case SPECIAL:
                return readSpecialData(buffer, dataType);
            default:
                throw new FBXFormatException("Unknown data category: " + dataType.getCategory());
        }
    }

    // 读取基本数据类型的数据
    private static Object readBasicData(ByteBuffer buffer, FBXDataType dataType)
            throws FBXFormatException {

        switch (dataType) {
            case SHORT:
                return buffer.getShort();
            case BOOLEAN:
                return readByte(buffer) == 1;
            case INT:
                return buffer.getInt();
            case FLOAT:
                return buffer.getFloat();
            case DOUBLE:
                return buffer.getDouble();
            case LONG:
                return buffer.getLong();
            default:
                throw new FBXFormatException("Unknown basic data type: " + dataType);
        }
    }

    // 读取特殊数据类型的数据
    private static Object readSpecialData(ByteBuffer buffer, FBXDataType dataType)
            throws IOException, FBXFormatException {

        switch (dataType) {
            case STRING:
                int length = (int) readUInt(buffer);
                return readString(buffer, length);
            case RAW:
                length = (int) readUInt(buffer);
                return readBytes(buffer, length);
            default:
                throw new FBXFormatException("Unknown special data type: " + dataType);
        }
    }

    // 读取数组类型的数据
    private static Object readArrayData(ByteBuffer buffer, FBXDataType dataType)
            throws IOException, FBXFormatException {

        int arrayLength = (int) readUInt(buffer);
        int encoding = (int) readUInt(buffer);
        int compressedLength = (int) readUInt(buffer);

        byte[] compressedData = readBytes(buffer, compressedLength);
        byte[] data;

        // 如果数据是压缩的，进行解压
        if (encoding == 1) {
            data = inflateData(compressedData, arrayLength * dataType.getSize());
        } else {
            data = compressedData;
        }

        // 验证数据长度是否正确
        if (data.length != arrayLength * dataType.getSize()) {
            throw new FBXFormatException("Array data length mismatch: expected " +
                    (arrayLength * dataType.getSize()) + ", got " + data.length);
        }

        ByteBuffer dataBuffer = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN);

        // 根据数组类型解析数据
        switch (dataType) {
            case FLOAT_ARRAY:
                float[] floats = new float[arrayLength];
                for (int i = 0; i < arrayLength; i++) {
                    floats[i] = dataBuffer.getFloat();
                }
                return floats;

            case DOUBLE_ARRAY:
                double[] doubles = new double[arrayLength];
                for (int i = 0; i < arrayLength; i++) {
                    doubles[i] = dataBuffer.getDouble();
                }
                return doubles;

            case LONG_ARRAY:
                long[] longs = new long[arrayLength];
                for (int i = 0; i < arrayLength; i++) {
                    longs[i] = dataBuffer.getLong();
                }
                return longs;

            case INT_ARRAY:
                int[] ints = new int[arrayLength];
                for (int i = 0; i < arrayLength; i++) {
                    ints[i] = dataBuffer.getInt();
                }
                return ints;

            case BOOLEAN_ARRAY:
                boolean[] bools = new boolean[arrayLength];
                for (int i = 0; i < arrayLength; i++) {
                    bools[i] = dataBuffer.get() == 1;
                }
                return bools;

            default:
                throw new FBXFormatException("Unknown array data type: " + dataType);
        }
    }

    // 使用Inflater进行Zlib解压（优化版）
    private static byte[] inflateData(byte[] data, int expectedLength)
            throws IOException, FBXFormatException {

        Inflater inflater = new Inflater();
        inflater.setInput(data);

        byte[] output = new byte[expectedLength];
        try {
            int resultLength = inflater.inflate(output);
            if (resultLength != expectedLength) {
                throw new FBXFormatException("Inflated data length mismatch: expected " +
                        expectedLength + ", got " + resultLength);
            }

            if (!inflater.finished()) {
                throw new FBXFormatException("Inflater did not finish");
            }
        } catch (DataFormatException e) {
            throw new FBXFormatException("Data format error during inflation", e);
        } finally {
            inflater.end();
        }

        return output;
    }

    // 从缓冲区读取指定长度的字节
    private static byte[] readBytes(ByteBuffer buffer, int length) {
        byte[] data = new byte[length];
        buffer.get(data);
        return data;
    }

    // 从缓冲区读取字符串（使用UTF-8编码）
    private static String readString(ByteBuffer buffer, int length) {
        if (length == 0) return "";

        byte[] data = new byte[length];
        buffer.get(data);
        return new String(data, java.nio.charset.StandardCharsets.UTF_8);
    }

    // 获取数据类型
    private static FBXDataType readDataType(ByteBuffer buffer) throws FBXFormatException {
        char typeChar = (char) buffer.get();
        return FBXDataType.fromCode(typeChar);
    }

    // 从缓冲区读取一个字节（无符号）
    private static int readByte(ByteBuffer buffer) {
        return buffer.get() & 0xFF;
    }

    // 从缓冲区读取一个无符号整数
    private static long readUInt(ByteBuffer buffer) {
        return buffer.getInt() & 0x00000000FFFFFFFFL;
    }
}
