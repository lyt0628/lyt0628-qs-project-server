package top.kzre.negame.game.character.entitybuilder;

import icu.lyt0628.qs.engine.GameObject;
import icu.lyt0628.qs.model.constant.EntityTypes;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.concurrent.ConcurrentHashMap;

/**
 * 最后投入外部使用的 实体工厂只有这一个，
 * 必须在这里注入大部分的实体环境
 */
@Component
public class EntityBuilderDispatcher implements EntityBuilder, EntityFactoryRegistry {
    private final ConcurrentHashMap<String, EntityBuilder> factoryMap = new ConcurrentHashMap<>();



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
    public Mono<GameObject> createEntity(EntityContext meta) {
        // TODO 预制体移到 更加外面的层次，先初始化完预制体，然后 进入 entityFactory 构建，最后把预制体过程中产生的所有对象启动，不可能等待世界帧，因为构建过程有些操作是异步的，在sprint-data 的线程池中进行的.

        // 启动预制体产生的所有对象
//        Mono.just(go.getTransform())
//                .expand(trans-> Flux.fromIterable(trans.getChildren(new ArrayList<>())))
//                .doOnNext(transform -> transform.getGameObject().start());

        return Mono.justOrEmpty(factoryMap.get(meta.getEntityType()))
                .flatMap(factory->factory.createEntity(meta));
//                .switchIfEmpty(Mono.error(new NoSuchEntityFactoryException(meta.getEntityType())));
    }

    @Override
    public void registerByEntityType(String type, EntityBuilder factory) {
        factoryMap.put(type, factory);
    }
}
