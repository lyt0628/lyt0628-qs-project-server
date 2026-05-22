package top.kzre.negame.world.builder;

import reactor.core.publisher.Mono;
import reactor.core.scheduler.Scheduler;
import top.kzre.neframework.engine.GameObject;
import top.kzre.neframework.engine.GameWorld;
import top.kzre.negame.world.entity.Entity;
import top.kzre.negame.world.entity.WorldAttributes;
import top.kzre.negame.world.prefab.PrefabInstantiator;

public class PrefabEntityBuilder implements EntityBuilder {

    private final PrefabInstantiator instantiator;

    public PrefabEntityBuilder(PrefabInstantiator instantiator) {
        this.instantiator = instantiator;
    }

    @Override
    public Mono<GameObject> createEntity(EntityContext context) {
        // 从目标世界获取专属调度器
        GameWorld world = context.world();
        Scheduler worldScheduler = world.attr(WorldAttributes.WORLD_SCHEDULER_KEY)
                .get()
                .orElseThrow(() -> new IllegalStateException(
                        "WorldThreadScheduler not set on world " + world.getWorldId()));

        // 异步执行：先返回一个 Mono，待订阅时在 worldScheduler 上运行创建逻辑
        return Mono.fromCallable(() -> {
                    // 1. 使用预制体实例化器创建基础 GameObject
                    GameObject go = instantiator.instantiate(
                            context.prefabPath(),
                            world,
                            context.position(),
                            context.rotation(),
                            null
                    );
                    // 2. 添加业务标识组件
                    Entity entity = new Entity(context.entityId(), context.entityRid(), context.entityType());
                    go.addComponent(entity);
                    // 3. 启动实体（注册到 EntityManager）
                    go.start();
                    return go;
                })
                .publishOn(worldScheduler); // 确保上面 Callable 及后续操作在世界线程执行
    }
}