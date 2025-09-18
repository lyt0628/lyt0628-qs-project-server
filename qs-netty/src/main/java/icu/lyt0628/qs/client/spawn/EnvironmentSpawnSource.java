package icu.lyt0628.qs.client.spawn;

import icu.lyt0628.physics.api.math.QuaternionImpl;
import icu.lyt0628.physics.api.math.Vector3Impl;
import icu.lyt0628.qs.constant.EntityTypes;
import icu.lyt0628.qs.domain.entityfactory.EntityFactoryDispatcher;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

/**
 * 静态环境 的spawn，在整个游戏发展过程中都不会发生改变的静态环境spawn
 * 从哪里读取模型文件呢，方式还是一样用 资源id 索引，但问题是放在哪里呢。
 * 我们需要一个 统一的资源loader。
 * 环境spawns 分两种，一是
 */
@Component
@Scope("prototype")
public class EnvironmentSpawnSource implements SpawnSource{
    private final EntityFactoryDispatcher entityFactory;

    public EnvironmentSpawnSource(EntityFactoryDispatcher entityFactory) {
        this.entityFactory = entityFactory;
    }

    @Override
    public Flux<SpawnTask> query(SpawnContext context) {

        return Flux.just(new DefaultSpawnTask(
                    "agent","agent", "p_samurai_agent",
                    new Vector3Impl(10, 10, 10), QuaternionImpl.identity,
                    EntityTypes.GENERIC_CHARACTER
            ));

//        Entity client = context.client();
//
//        GameEntityManager entityManager = client.getComponent(GameEntityManager.class);
//        if(entityManager.existsGameEntity("agent")){
//            return Flux.just( new SimpleSpawnEntity(
//                    "agent","agent", "p_samurai_agent",
//                    new Vector3Impl(10, 10, 10), Vector3Impl.zero,
//                    EntityTypes.GENERIC_CHARACTER,
//                    false, entityManager.getGameEntity("agent").getGameObject()
//            ));
//        }
//
//        ClientWorldHolder worldHolder = client.getComponent(ClientWorldHolder.class);
//        EntityContext entityContext = new EntityContextImpl(
//                "agent","agent", EntityTypes.GENERIC_CHARACTER,
//                client, worldHolder.getWorld(), "p_samurai_agent"
//        );
//        // 方便起见，先block
//        GameEntity agent = entityFactory.getEntity(entityContext).block();
//
//        var spawnEntity = new SpawnEntityBehaviour( // 角色上的组件可以得到Spawn 通知
//                "agent","agent", "p_samurai_agent",
//                new Vector3Impl(10, 10, 10), Vector3Impl.zero,
//                EntityTypes.GENERIC_CHARACTER,false);
//        // agent 重入了
//        assert agent != null;
//        agent.getGameObject().addComponent(spawnEntity);
//        // TODO 交互实体在服务器的对象，使用预制体实现
//        return Flux.just(
//                spawnEntity
//        );

    }

    @Override
    public boolean isDirty(SpawnContext context) {
        return false;
    }
}
