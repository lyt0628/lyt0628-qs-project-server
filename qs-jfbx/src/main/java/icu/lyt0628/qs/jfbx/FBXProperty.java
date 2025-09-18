package icu.lyt0628.qs.jfbx;

public class FBXProperty {
    private final FBXDataType dataType;
    private final Object data;
    private final FBXNode parent;

    public FBXProperty(FBXDataType dataType, Object data, FBXNode parent) {
        this.dataType = dataType;
        this.data = data;
        this.parent = parent;
    }

    public FBXDataType getDataType() {
        return dataType;
    }

    public FBXNode getParent() {
        return parent;
    }

    public Object getData() {
        return data;
    }

    @Override
    public String toString() {
        return "FBXProperty [type=" + dataType + ", data=" + data + "]";
    }
}