package icu.lyt0628.qs.core.service.player;

import icu.lyt0628.qs.core.domain.item.PropFactoryFacade;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import top.kzre.neframework.core.Entity;
import top.kzre.negame.abstraction.player.PlayerSession;
import top.kzre.negame.gateway.util.ClientEntityUtils;

import java.util.Optional;

@Slf4j
@Service
public class PlayerInventoryActionServiceImpl implements PlayerInventoryActionService {


    private final PlayerInventoryService playerInventoryService;
    private final PropFactoryFacade propFactoryFacade;

    public PlayerInventoryActionServiceImpl(PlayerInventoryService playerInventoryService, PropFactoryFacade propFactoryFacade) {
        this.playerInventoryService = playerInventoryService;
        this.propFactoryFacade = propFactoryFacade;
    }

    @Override
    public Mono<Void> dropItem(Entity client, String itemId, int amount) {
        Optional<String> playerOpt = ClientEntityUtils.findPlayerId(client);
        if (playerOpt.isEmpty()) {
            return Mono.error(new IllegalStateException());
        }
        String playerId = playerOpt.get();
        log.info("[InventoryAction] dropItem requested: playerId={}, itemId={}, amount={}", playerId, itemId, amount);

        // 1. 参数校验
        if (itemId == null || itemId.isBlank()) {
            log.error("[InventoryAction] dropItem: itemId is null or empty");
            return Mono.error(new IllegalArgumentException("itemId cannot be null or empty"));
        }
        if (amount <= 0) {
            log.error("[InventoryAction] dropItem: amount must be positive, got {}", amount);
            return Mono.error(new IllegalArgumentException("amount must be positive"));
        }

        // 2. 获取玩家数据组件
        PlayerSession playerData = client.requireComponent(PlayerSession.class);
        if (playerData == null) {
            log.error("[InventoryAction] dropItem: PlayerData component not found for client {}", client.getId());
            return Mono.error(new IllegalStateException("PlayerData not found"));
        }

        // 3. 检查物品持有量
        return playerInventoryService.hasItem(playerId, itemId)
                .flatMap(has -> {
                    if (!has) {
                        log.warn("[InventoryAction] dropItem: player does not own item {}, playerId={}", itemId, playerId);
                        return Mono.error(new IllegalArgumentException("Player does not own item: " + itemId));
                    }
                    return playerInventoryService.getItemCount(playerId, itemId);
                })
                .flatMap(count -> {
                    if (count < amount) {
                        log.warn("[InventoryAction] dropItem: insufficient amount, have {}, need {}, playerId={}, itemId={}",
                                count, amount, playerId, itemId);
                        return Mono.error(new IllegalArgumentException("Insufficient item amount"));
                    }

                    // 4. 执行丢弃操作：从背包移除物品
                    log.debug("[InventoryAction] dropItem: removing {} of item {} from inventory", amount, itemId);
                    return playerInventoryService.removeItem(playerId, itemId, amount);
                })
                .doOnSuccess(v -> log.info("[InventoryAction] dropItem success: playerId={}, itemId={}, amount={}", playerId, itemId, amount))
                .doOnError(e -> log.error("[InventoryAction] dropItem failed: playerId={}, itemId={}, amount={}", playerId, itemId, amount, e))
                .then();
    }

    @Override
    public Mono<Void> useProp(Entity client, String itemId) {
        return Mono.empty();
//        String playerId = ClientEntityUtils.getPlayerId(client);
//        log.info("[InventoryAction] useProp requested: playerId={}, itemId={}", playerId, itemId);
//
//        // 1. 参数校验
//        if (itemId == null || itemId.isBlank()) {
//            log.error("[InventoryAction] useProp: itemId is null or empty");
//            return Mono.error(new IllegalArgumentException("itemId cannot be null or empty"));
//        }
//
//        // 2. 获取玩家数据组件
//
//        PlayerSession playerData  = client.getComponent(PlayerSession.class);
//        if (playerData == null) {
//            log.error("[InventoryAction] useProp: PlayerData component not found for client {}", client.getId());
//            return Mono.error(new IllegalStateException("PlayerData not found"));
//        }
//
//        // 3. 检查是否拥有该道具
//        return playerInventoryService.hasProp(playerId, itemId)
//                .flatMap(has -> {
//                    if (!has) {
//                        log.warn("[InventoryAction] useProp: player does not own item {}, playerId={}", itemId, playerId);
//                        return Mono.error(new IllegalArgumentException("Player does not own item: " + itemId));
//                    }
//                    // TODO 构建道具领域对象, 缓存
//                    EntityManager entityManager = client.getComponent(EntityManager.class);
//                    String entityId = playerData.getCharacterEntityId();
//                    GameObject playerGo = entityManager.getEntityx(entityId);
//
//                    return propFactoryFacade.getProp(itemId, playerGo)
//                            .flatMap(prop -> {
//                                prop.use();
//                                // 4. 使用道具（扣除1个）
//                                log.debug("[InventoryAction] useProp: consuming 1 of item {}", itemId);
//                                return playerInventoryService.removeItem(playerId, itemId, 1);
//                            });
//
//                })
//                .doOnSuccess(v -> log.info("[InventoryAction] useProp success: playerId={}, itemId={}", playerId, itemId))
//                .doOnError(e -> log.error("[InventoryAction] useProp failed: playerId={}, itemId={}", playerId, itemId, e))
//                .then();
    }
}