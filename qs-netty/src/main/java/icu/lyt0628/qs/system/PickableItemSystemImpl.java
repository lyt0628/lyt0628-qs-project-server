package icu.lyt0628.qs.system;

import icu.lyt0628.qs.client.spawn.GameEntityManager;
import icu.lyt0628.qs.common.ecs.Entity;
import icu.lyt0628.qs.core.world.components.GameObject;
import icu.lyt0628.qs.domain.GameEntity;
import icu.lyt0628.qs.domain.PickableItem;
import icu.lyt0628.qs.model.item.ItemType;
import icu.lyt0628.qs.service.PlayerInventoryService;
import icu.lyt0628.qs.util.ClientEntityUtils;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class PickableItemSystemImpl implements PickableItemSystem {
    private final PlayerInventoryService playerInventoryService;

    public PickableItemSystemImpl(PlayerInventoryService playerInventoryService) {
        this.playerInventoryService = playerInventoryService;
    }

    @Override
    public Mono<Void> pickup(Entity client, String entityId) {
        return Mono.defer(()->{
            GameEntityManager entityManager = client.getComponent(GameEntityManager.class);
            if(entityManager.existsGameEntity(entityId)){
                GameEntity itemEntity = entityManager.getGameEntity(entityId);
                GameObject go = itemEntity.getGameObject();
                if(go.containsComponent(PickableItem.class)){
                    PickableItem item = go.getComponent(PickableItem.class);
                    if(!item.isPicked()){
                        item.setPicked(true); // 实体的销毁等待spawns通知,标识拾取防止重入

                        String itemId = item.getItemId();
                        ItemType itemType = item.getItemType();

                        String playerId = ClientEntityUtils.getPlayerId(client);
                        return playerInventoryService.addItem(playerId, itemId, itemType);
                    }
                }
            }
            return Mono.empty();
        });
    }
}
