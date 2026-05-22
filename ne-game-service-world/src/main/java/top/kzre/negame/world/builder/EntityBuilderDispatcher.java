package top.kzre.negame.world.builder;

import reactor.core.publisher.Mono;
import top.kzre.neframework.engine.GameObject;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class EntityBuilderDispatcher implements EntityBuilder {

    private final Map<String, EntityBuilder> builderMap = new ConcurrentHashMap<>();
    private final EntityBuilder defaultBuilder;

    /**
     * @param defaultBuilder 当找不到类型匹配的 Builder 时使用的默认构建器
     */
    public EntityBuilderDispatcher(EntityBuilder defaultBuilder) {
        this.defaultBuilder = defaultBuilder;
    }

    public void register(String entityType, EntityBuilder builder) {
        builderMap.put(entityType, builder);
    }

    @Override
    public Mono<GameObject> createEntity(EntityContext context) {
        EntityBuilder builder = builderMap.get(context.entityType());
        if (builder != null) {
            return builder.createEntity(context);
        }
        // 回退到默认构建器
        return defaultBuilder.createEntity(context);
    }
}