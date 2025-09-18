package icu.lyt0628.qs.jfbx;

/**
 * 我们使用 fbx 而不是 obj 的原因是 obj 不支持蒙皮数据
 * 虽然叫file,但我们并不关心 文件系统属性
 */
public class FBXFile {
    private final int version;
    private final FBXNode rootNode;

    public FBXFile(int version, FBXNode rootNode) {
        this.version = version;
        this.rootNode = rootNode;
    }


    public FBXNode getRootNode() {
        return rootNode;
    }

    public int getVersion() {
        return version;
    }

    @Override
    public String toString() {
        return "FBXFile [version=" + version + "]";
    }
}