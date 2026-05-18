package icu.lyt0628.qs.engine;

/**
 * 处于游戏世界的组件
 */
public interface ObjectBehaviour {
    void start();
    void update();
    void onDestroy();
    void enable();
    void disable();
    GameObject getGameObject();
    boolean enabled();
}
