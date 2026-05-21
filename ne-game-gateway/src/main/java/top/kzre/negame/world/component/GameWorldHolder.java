package top.kzre.negame.world.component;

import icu.lyt0628.qs.core.ComponentBase;
import icu.lyt0628.qs.core.service.WorldManager;
import io.netty.channel.ChannelHandlerContext;
import top.kzre.neframework.engine.GameWorld;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

/**
 * 为每个客户端创建一个游戏世界，一直保持，
 * 当 enable/disable 时执行初始化和清空。
 * 使用独立单线程调度器执行世界更新，避免阻塞 Netty I/O 线程。
 */
@Slf4j
@Scope("prototype")
@Component
public class GameWorldHolder extends ComponentBase {

    @Getter
    private GameWorld world;
    private final WorldManager worldManager;

    private ScheduledExecutorService worldExecutor;
    private ScheduledFuture<?> updateFuture;

    public GameWorldHolder(WorldManager worldManager) {
        this.worldManager = worldManager;
    }

    public String getWorldId() {
        return world.getWorldId();
    }

    @Override
    public void onStart() {
        world = worldManager.createWorld();
        // 为每个世界分配一个专用的单线程调度器
        worldExecutor = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "world-update-" + world.getWorldId());
            t.setDaemon(true);
            return t;
        });
    }

    @Override
    public void onEnable() {

        long timeStepMs = worldManager.getTimeStep();
        updateFuture = worldExecutor.scheduleAtFixedRate(
                () -> {
                    try {
                        world.update(timeStepMs);
                    } catch (Exception e) {
                        log.error("World update error for world {}", world.getWorldId(), e);
                    }
                },
                0, timeStepMs, TimeUnit.MILLISECONDS
        );
    }

    /**
     * 当玩家离开游戏世界时，disable 该组件。
     * 保留世界实例，但清空所有对象并停止更新。
     */
    @Override
    public void onDisable() {
        if (updateFuture != null) {
            updateFuture.cancel(false);
            updateFuture = null;
        }
        world.destroyAllGameObjects();
    }

    @Override
    public void onDestroy() {
        if (worldExecutor != null) {
            worldExecutor.shutdownNow();
            worldExecutor = null;
        }
        worldManager.destroyWorld(world);
    }
}