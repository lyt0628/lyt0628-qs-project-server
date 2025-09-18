
package icu.lyt0628.qs.core.world;

import icu.lyt0628.physics.api.PhysicWorld;
import icu.lyt0628.physics.api.math.Vector3Impl;
import icu.lyt0628.qs.config.WorldConfig;
import icu.lyt0628.qs.core.world.components.GameObject;
import icu.lyt0628.qs.core.world.components.GameObjectImpl;
import icu.lyt0628.qs.core.world.components.ObjectBehaviour;
import icu.lyt0628.qs.core.world.components.Transform;
import io.netty.channel.EventLoop;
import io.netty.util.concurrent.ScheduledFuture;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Service;

import java.util.LinkedList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

@Slf4j
@Getter
@Service
@Scope("prototype")
public class GameWorldImpl implements GameWorld {
    @Getter @Setter
    private String worldId;

    private final PhysicWorld world;
    private final WorldConfig worldConfig;
    private final List<GameObject> gameObjects;
    private EventLoop eventLoop;

    private final AtomicLong time = new AtomicLong(0);
    private final AtomicLong lastTime = new AtomicLong(0);
    private ScheduledFuture<?> updateFuture;

    public GameWorldImpl(WorldConfig worldConfig,
                         PhysicWorld world) {
        this.world = world;
        this.worldConfig = worldConfig;

        this.gameObjects = new LinkedList<>();

        world.setGravity(new Vector3Impl(0, worldConfig.getGravity(), 0));

    }

    @Override
    public void initialize(EventLoop eventLoop){
        this.eventLoop = eventLoop;
        startUpdateTask();
    }



    private void startUpdateTask() {
        // 因为调度在同一个事件循环中，所以如果前面的任务执行慢了，也会被等待到下一帧执行

        updateFuture = eventLoop.scheduleAtFixedRate(
                this::updateWorldPerFrame,
                0,
                worldConfig.getTimeStep(),
                TimeUnit.MILLISECONDS
        );
    }

    public void updateWorldPerFrame() {
        lastTime.set(time.get());
        long deltaTimeMs = worldConfig.getTimeStep();
        time.addAndGet(deltaTimeMs);

        world.update(deltaTimeMs);

        gameObjects.stream().filter(GameObject::enabled)
                .flatMap(go -> go.getComponents().stream())
                .filter(ObjectBehaviour::enabled)
                .toList().forEach(ObjectBehaviour::update);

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

    // TODO 提供额外销毁实体的方法
    /**
     * 销毁大世界
     */
    public void destroy() {
        if (updateFuture != null) {
            updateFuture.cancel(false);
        }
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
}
