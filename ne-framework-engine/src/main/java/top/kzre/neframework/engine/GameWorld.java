package top.kzre.neframework.engine;


import icu.lyt0628.physics.api.PhysicWorld;
import top.kzre.neframework.common.util.Attribute;
import top.kzre.neframework.common.util.AttributeKey;

/**
 * 提供游戏世界服务，一个服务维护一个游戏世界
 */
public interface GameWorld {
    String getWorldId();

    PhysicWorld getWorld();

    void update(long timeStep);

    GameObject createGameObject();

    void destroyAllGameObjects();


    float getTime();

    long getTimeMillis();

    float getDeltaTime();

    // 钩子注册
    void addListener(GameWorldListener listener);

    void removeListener(GameWorldListener listener);

    <T> Attribute<T> attr(AttributeKey<T> key);

    <T> boolean hasAttr(AttributeKey<T> key);
}
