package icu.lyt0628.qs.util;

public interface Disposable {
    /**
     * 释放资源，适用于池化或非托管资源
     */
    void dispose();
}
