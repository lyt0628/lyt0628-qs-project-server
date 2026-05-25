//package icu.lyt0628.qs.core.domain.entitybuilder;
//
//import icu.lyt0628.qs.core.domain.character.generic.GenericCharacterInitializer;
//import icu.lyt0628.qs.core.service.GenericCharacterService;
//import icu.lyt0628.qs.engine.GameObject;
//import icu.lyt0628.qs.model.story.NoSuchStoryPointException;
//import org.springframework.stereotype.Component;
//import reactor.core.publisher.Mono;
//
/// **
// * 这里的角色构建是基于查表的，请务必不要在前面的预制体上添加
// * 重复组件
// */
//@Component
//public class GenericCharacterEntityBuilder implements EntityBuilder {
//    private final GenericCharacterService genericCharacterService;
//    private final GenericCharacterInitializer genericCharacterInitializer;
//    private final PrefabEntityBuilder prefabEntityBuilder;
//
//    public GenericCharacterEntityBuilder(GenericCharacterService genericCharacterService, GenericCharacterInitializer genericCharacterInitializer, PrefabEntityBuilder prefabEntityBuilder) {
//        this.genericCharacterService = genericCharacterService;
//
//        this.genericCharacterInitializer = genericCharacterInitializer;
//        this.prefabEntityBuilder = prefabEntityBuilder;
//    }
//
//    @Override
//    public Mono<GameObject> createEntity(EntityContext meta) {
//        return prefabEntityBuilder.createEntity(meta)
//                .flatMap(gameObject -> genericCharacterService
//                        .getGenericCharacterByEntityRid(meta.getEntityRid())
//                        .flatMap(character -> genericCharacterInitializer.initialize(gameObject)
//                        .then(Mono.just(gameObject))));
//
//    }
//
//}
