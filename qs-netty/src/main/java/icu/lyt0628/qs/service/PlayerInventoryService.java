package icu.lyt0628.qs.service;

import icu.lyt0628.qs.model.item.ItemModel;
import icu.lyt0628.qs.model.item.ItemType;
import reactor.core.publisher.Mono;

/**
 * 仅提供查询功能，因为其他行动什么的需要涉及复杂的
 * 实体状态，由 ECS 完成，Service仅仅提供无状态的
 * 面向数据库的操作, 简单从CRUD
 */
public interface PlayerInventoryService {

    boolean hasItem(String playerId, String itemId);
    void addItem(String playerId, ItemModel item);

    /**
     * 把数据库中有原型的物品，克隆一份，然后添加到玩家仓库
     */
    Mono<Void> addItem(String playerId, String itemId, ItemType itemType);
    void removeItem(String playerId, String itemId);
    boolean hasItemClass(String playerId, String classId);
    boolean hasProp(String playerId, String propClassId);
    Mono<Void> decreaseProp(String playerId, String propClassId);
}
