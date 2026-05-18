package top.kzre.negame.game.character.entitybuilder;


import icu.lyt0628.qs.core.domain.PickableItem;
import icu.lyt0628.qs.core.service.entity.PickableItemService;
import icu.lyt0628.qs.engine.GameObject;
import icu.lyt0628.qs.model.constant.EntityTypes;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import top.kzre.negame.game.entity.config.EntityMapping;

/**
 * 动态的实体一般都不要使用预制体，而是使用实体工厂
 */
@EntityMapping(EntityTypes.PICKABLE_ITEM)
public class PickableItemEntityBuilder implements EntityBuilder {
    private final PickableItemService pickableItemService;
    private final PrefabEntityBuilder prefabEntityBuilder;
    public PickableItemEntityBuilder(PickableItemService pickableItemService, PrefabEntityBuilder prefabEntityBuilder) {
        this.pickableItemService = pickableItemService;
        this.prefabEntityBuilder = prefabEntityBuilder;
    }

    @Override
    public Mono<GameObject> createEntity(EntityContext meta) {
        return prefabEntityBuilder.createEntity(meta)
                .flatMap(gameObject -> pickableItemService
                        .getByEntityRid(meta.getEntityRid())
                        .flatMap(model->{

                            PickableItem pickableItem;
                            if (!gameObject.containsComponent(PickableItem.class)) {
                                pickableItem = new PickableItem(model.getItemId(), model.getItemClassId() , model.getItemType(), false);
                                gameObject.addComponent(pickableItem);
                            } else {
                                throw new RuntimeException(); // 拾取物品的初始化不允许重入
                            }

                            return Mono.just(gameObject);
                        }));

    }
}
