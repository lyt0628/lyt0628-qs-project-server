package icu.lyt0628.qs.jfbx;

import java.util.HashMap;
import java.util.Map;

public enum FBXDataType {
    SHORT('Y', 2, FBXDataCategory.BASIC),
    BOOLEAN('C', 1, FBXDataCategory.BASIC),
    INT('I', 4, FBXDataCategory.BASIC),
    FLOAT('F', 4, FBXDataCategory.BASIC),
    DOUBLE('D', 8, FBXDataCategory.BASIC),
    LONG('L', 8, FBXDataCategory.BASIC),
    FLOAT_ARRAY('f', 4, FBXDataCategory.ARRAY),
    DOUBLE_ARRAY('d', 8, FBXDataCategory.ARRAY),
    LONG_ARRAY('l', 8, FBXDataCategory.ARRAY),
    INT_ARRAY('i', 4, FBXDataCategory.ARRAY),
    BOOLEAN_ARRAY('b', 1, FBXDataCategory.ARRAY),
    STRING('S', 0, FBXDataCategory.SPECIAL),
    RAW('R', 0, FBXDataCategory.SPECIAL);

    private static final Map<Character, FBXDataType> CODE_MAP = new HashMap<>();

    static {
        for (FBXDataType type : values()) {
            CODE_MAP.put(type.code, type);
        }
    }

    private final char code;
    private final int size;
    private final FBXDataCategory category;

    private FBXDataType(char code, int size, FBXDataCategory category) {
        this.code = code;
        this.size = size;
        this.category = category;
    }

    public static FBXDataType fromCode(char code) throws FBXFormatException {
        FBXDataType type = CODE_MAP.get(code);
        if (type == null) {
            throw new FBXFormatException("Unknown FBX data type code: '" + code + "'");
        }
        return type;
    }

    public char getCode() {
        return code;
    }

    public int getSize() {
        return size;
    }

    public FBXDataCategory getCategory() {
        return category;
    }

    public boolean isArray() {
        return category == FBXDataCategory.ARRAY;
    }

    @Override
    public String toString() {
        return name().charAt(0) + name().substring(1).toLowerCase().replace('_', ' ');
    }
}