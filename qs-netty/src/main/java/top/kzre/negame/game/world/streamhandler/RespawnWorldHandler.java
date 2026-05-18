package top.kzre.negame.game.world.streamhandler;


import icu.lyt0628.qs.proto.msg.world.v2.ProgressEvent;
import org.springframework.beans.factory.annotation.Qualifier;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import top.kzre.neframework.common.Empty;
import top.kzre.neframework.config.RequestMapping;
import top.kzre.neframework.core.Entity;
import top.kzre.neframework.network.MonoToFluxHandler;
import top.kzre.neframework.network.RequestContext;
import top.kzre.neframework.network.Session;
import top.kzre.neframework.network.SessionAttrKeys;
import top.kzre.negame.abstraction.util.EntityTaskCoordinatorFactory;
import top.kzre.negame.abstraction.util.progress.TaskCoordinator;
import top.kzre.negame.game.world.RespawnWorldEventBus;
import top.kzre.negame.net.util.SimpleProtoOutMessageMapper;

import java.util.Optional;


@RequestMapping(path = "cs/world/respawn", mapperClass = SimpleProtoOutMessageMapper.class)
public class RespawnWorldHandler extends MonoToFluxHandler<Empty, ProgressEvent> {

    private final EntityTaskCoordinatorFactory respawnWorldTaskCoordinator;
    private final RespawnWorldEventBus respawnWorldEventBus;
    public RespawnWorldHandler(
            @Qualifier("respawnWorldTaskCoordinator") EntityTaskCoordinatorFactory respawnWorldTaskCoordinator, RespawnWorldEventBus respawnWorldEventBus) {
        this.respawnWorldTaskCoordinator = respawnWorldTaskCoordinator;
        this.respawnWorldEventBus = respawnWorldEventBus;
    }

    @Override
    protected Flux<ProgressEvent> handleMono(Empty request, RequestContext context) {
        Session session = context.getSession();
        Optional<Entity> entityOpt = session.attr(SessionAttrKeys.CLIENT).get();
        if(entityOpt.isEmpty()){
            return Flux.error(new IllegalStateException());
        }
        Entity client = entityOpt.get();

        // 1. 发送respawn事件，重置所有同步完成


        // 2. 开启所有外部控制，停止所有实体逻辑


        // 任务协调器处理异步任务


        // 完成后关闭外部控制，恢复实体行为.


        // 结束




        return null;
    }
}
