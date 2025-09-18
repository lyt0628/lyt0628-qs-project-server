package icu.lyt0628.qs.core.resource;

/**
 * 这个接口用来封装文件表现的资源。
 * 程序用的资源类型接口.
 * 不要现在就做得太复杂了。
 * 我们现在需求是
 * 从本地文件系统加载 fbx 文件。仅此
 * string -locator-> location -provider-> object
 */
public interface Asset {
    /**
     * 获取文件名称
     */
    String getName();

    /**
     * 获取整个文件，以字节格式给出
     */
    byte[] getBytes();
}