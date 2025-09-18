package icu.lyt0628.qs.client.util;

import icu.lyt0628.qs.client.ConnectionHolder;
import icu.lyt0628.qs.common.ecs.ComponentBase;
import icu.lyt0628.qs.core.world.GameWorld;
import icu.lyt0628.qs.service.WorldManager;
import lombok.Getter;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

/**
 * 负责为客户端提供物理大世界
 */
@Scope("prototype")
@Component
public class ClientWorldHolder extends ComponentBase {
    @Getter
    private GameWorld world;
    private final WorldManager worldManager;

    public ClientWorldHolder(WorldManager worldManager) {
        this.worldManager = worldManager;
    }

//    @Override
    public String getWorldId() {
        return world.getWorldId();
    }

    /**
     * ObjectBehaviour 的组件能在全生命周期访问到大世界,
     * 但是 Component级别就不行,必须在启动之后
     */
    @Override
    public void onEnable() {
        world = worldManager.createWorld(); // TODO 用组件销毁的形式，把生命周期提升到 start-destroy
        ConnectionHolder connectionHolder = getEntity().getComponent(ConnectionHolder.class);
        world.initialize(connectionHolder.getChannelHandlerContext().channel().eventLoop());
    }

    /**
     * 销毁大世界
     */
    @Override
    public void onDisable() {
        worldManager.destroyWorld(world);
    }
}
