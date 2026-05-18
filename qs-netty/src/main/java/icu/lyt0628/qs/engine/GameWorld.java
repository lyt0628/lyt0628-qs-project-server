package icu.lyt0628.qs.engine;


import icu.lyt0628.physics.api.PhysicWorld;

/**
 * 提供游戏世界服务，一个服务维护一个游戏世界
 */
public interface GameWorld {
    String getWorldId();

    /**
     * TODO 暴露更新，或者用内部定时器
     */
//    void initialize(EventLoop eventLoop);
    PhysicWorld getWorld();

    void update(long timeStep);

    GameObject createGameObject();

    void destroyAllGameObjects();

    /**
     * 世界启动到最近更新的事件，以秒为单位
     */
    float getTime();
    long getTimeMillis();
    float getDeltaTime();

    // 钩子注册
    void addListener(GameWorldListener listener);
    void removeListener(GameWorldListener listener);
}
