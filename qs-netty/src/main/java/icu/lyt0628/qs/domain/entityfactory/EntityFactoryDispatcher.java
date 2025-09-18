package icu.lyt0628.qs.domain.entityfactory;

import icu.lyt0628.qs.constant.EntityTypes;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.concurrent.ConcurrentHashMap;

/**
 * 最后投入外部使用的 实体工厂只有这一个，
 * 必须在这里注入大部分的实体环境
 */
@Component
public class EntityFactoryDispatcher implements EntityFactory, EntityFactoryRegistry {
    private final ConcurrentHashMap<String, EntityFactory> factoryMap = new ConcurrentHashMap<>();

//    private final PrefabEntityFactory defaultFactory;

    public EntityFactoryDispatcher(GenericCaracterEntityFactory genericCaracterEntityFactory,
                                   PlayerCharacterEntityFactory playerCharacterEntityFactory) {

        // TODO 现在必须手动配置， 用后置处理器自动配置
        registerByTag(EntityTypes.PLAYER_CHARACTER, playerCharacterEntityFactory);
        registerByTag(EntityTypes.GENERIC_CHARACTER, genericCaracterEntityFactory);
        registerByTag(EntityTypes.AGENT_SAMURAI, genericCaracterEntityFactory);
    }

//    private void prepareEntityEnvironment(GameEntity e,EntityContext meta) {
//        GameObject go = e.getGameObject();
//        // 也有可能已经在前面就装配的组件，这里的代码只是做一个补全
//        // 如果上游是 PrefabEntityFactory， 那就已经装配了
//        if(!go.containsComponent(ClientHolderBehaviour.class)){
//            var clientHolderBehaviour = new ClientHolderBehaviour();
//            clientHolderBehaviour.setClient(meta.getClient());
//            e.getGameObject().addComponent(clientHolderBehaviour);
//        }
//
//    }

    @Override
    public Mono<Void> initializeEntity(EntityContext meta) {
        // TODO 预制体移到 更加外面的层次，先初始化完预制体，然后 进入 entityFactory 构建，最后把预制体过程中产生的所有对象启动，不可能等待世界帧，因为构建过程有些操作是异步的，在sprint-data 的线程池中进行的.

        // 启动预制体产生的所有对象
//        Mono.just(go.getTransform())
//                .expand(trans-> Flux.fromIterable(trans.getChildren(new ArrayList<>())))
//                .doOnNext(transform -> transform.getGameObject().start());

        return Mono.justOrEmpty(factoryMap.get(meta.getEntityType()))
                .flatMap(factory->factory.initializeEntity(meta));
    }

    @Override
    public void registerByTag(String tag, EntityFactory factory) {
        factoryMap.put(tag, factory);
    }
}
