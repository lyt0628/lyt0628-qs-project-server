package top.kzre.neframework.core;

public interface Component {
    Entity getEntity();

    void onStart();

    void onEnable();

    void onDisable();

    void onDestroy();

    boolean isActive();

    /**
     * 如果 active 为 false 那么 实体enable的时候不会调用它的enable
     */
    void setActive(boolean b);
}
