
package icu.lyt0628.qs.engine;

import icu.lyt0628.physics.api.PhysicWorld;
import icu.lyt0628.physics.api.math.Vector3Impl;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

import java.util.LinkedList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

@Slf4j
@Getter
public final class GameWorldImpl implements GameWorld {
    @Getter @Setter
    private String worldId;

    private final PhysicWorld world;

    private final float gravity;
    private final List<GameObject> gameObjects;


    private final AtomicLong time = new AtomicLong(0);
    private final AtomicLong lastTime = new AtomicLong(0);

    private final CompositeGameWorldListener listener = new CompositeGameWorldListener();
    public GameWorldImpl(PhysicWorld world, float gravity) {
        this.world = world;

        this.gravity = gravity;
        this.gameObjects = new LinkedList<>();

        world.setGravity(new Vector3Impl(0, gravity, 0));

    }
    /**
     * 更新时间步，毫秒，
     * 一般是 16 ms, 即 60fps
     */
    @Override
    public void update(long timeStep) {
        lastTime.set(time.get());

        time.addAndGet(timeStep);

        world.update(timeStep);
        gameObjects.stream().filter(GameObject::enabled)
                .flatMap(go -> go.getComponents().stream())
                .filter(ObjectBehaviour::enabled)
                .toList().forEach(ObjectBehaviour::update);

        this.listener.afterUpdate(this, timeStep);
    }

    @Override
    public GameObject createGameObject() {
        var trans = new Transform();
        var go = new GameObjectImpl(UUID.randomUUID().toString(), trans, this);
        gameObjects.add(go);
        // 不会自动启动，由外部上下文启动
//        if(autoStart) go.start();
        return go;
    }

    @Override
    public void destroyAllGameObjects() {
        for (GameObject gameObject : gameObjects) {
            if(gameObject != null){
                gameObject.destroy();
            }
        }
    }

    @Override
    public float getTime() { return time.get() / 1000f; }
    @Override
    public long getTimeMillis() { return time.get(); }
    @Override
    public float getDeltaTime() { return (time.get() - lastTime.get()) / 1000f; }

    @Override
    public void addListener(GameWorldListener listener) {
        this.listener.register(listener);
    }

    @Override
    public void removeListener(GameWorldListener listener) {
        this.listener.unregister(listener);
    }
}
