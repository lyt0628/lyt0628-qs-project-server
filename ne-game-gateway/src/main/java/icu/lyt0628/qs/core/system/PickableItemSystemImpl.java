package icu.lyt0628.qs.core.system;

import icu.lyt0628.qs.core.domain.GameEntity;
import icu.lyt0628.qs.core.domain.PickableItem;
import icu.lyt0628.qs.core.service.player.PlayerInventoryService;
import icu.lyt0628.qs.model.item.ItemType;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import top.kzre.neframework.core.Entity;
import top.kzre.neframework.engine.GameObject;
import top.kzre.negame.gateway.util.ClientEntityUtils;
import top.kzre.negame.world.spawn.EntityManager;

import java.util.Optional;

@Service
public class PickableItemSystemImpl implements PickableItemSystem {
    private final PlayerInventoryService playerInventoryService;

    public PickableItemSystemImpl(PlayerInventoryService playerInventoryService) {
        this.playerInventoryService = playerInventoryService;
    }

    @Override
    public Mono<Void> pickup(Entity client, String entityId) {
        return Mono.defer(() -> {
            EntityManager entityManager = client.requireComponent(EntityManager.class);
            if (entityManager.existsEntity(entityId)) {
                GameEntity itemEntity = entityManager.getGameEntity(entityId);
                GameObject go = itemEntity.getGameObject();
                if (go.containsComponent(PickableItem.class)) {
                    PickableItem item = go.requireComponent(PickableItem.class);
                    if (!item.isPicked()) {
                        item.setPicked(true); // 实体的销毁等待spawns通知,标识拾取防止重入

                        String itemId = item.getItemId();
                        ItemType itemType = item.getItemType();

                        Optional<String> playerOpt = ClientEntityUtils.findPlayerId(client);
                        if (playerOpt.isEmpty()) {
                            return Mono.error(new IllegalStateException());
                        }
                        String playerId = playerOpt.get();
                        return playerInventoryService.addNewItem(playerId, itemId, itemType);
                    }
                }
            }
            return Mono.empty();
        });
    }
}
