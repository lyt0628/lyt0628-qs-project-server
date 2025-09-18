package icu.lyt0628.qs.core.world;


import icu.lyt0628.physics.api.PhysicWorld;
import icu.lyt0628.qs.core.world.components.GameObject;
import io.netty.channel.EventLoop;

/**
 * 提供游戏世界服务，一个服务维护一个游戏世界
 */
public interface GameWorld {
    String getWorldId();
    void initialize(EventLoop eventLoop);
    PhysicWorld getWorld();
    GameObject createGameObject();

    /**
     * 世界启动到最近更新的事件，以秒为单位
     */
    float getTime();
    long getTimeMillis();
    float getDeltaTime();

}
