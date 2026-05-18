package icu.lyt0628.qs.core;

public interface EntityExtendedState {
    /**
     * 往状态中存入某值
     */
    <T> void put(Object key, T value);

    boolean containsKey(Object key);

    /**
     * 从状态中取出某值，如果没有记录则为null
     */
    <T> T get(Object key);

    /**
     * 移除记录，返回值，如果没有记录返回null
     */
    <T> T remove(Object key);
}
