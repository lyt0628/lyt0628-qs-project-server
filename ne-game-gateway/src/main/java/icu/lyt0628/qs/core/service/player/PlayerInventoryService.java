package icu.lyt0628.qs.core.service.player;

import icu.lyt0628.qs.core.model.ItemStack;
import icu.lyt0628.qs.model.item.ItemType;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

/**
 * 低级服务类，用于操作玩家仓库
 */
public interface PlayerInventoryService {

    // ---------- 原有方法（保持不变） ----------
    Mono<Void> addNewItem(String playerId, String itemClassId, ItemType itemType);

    Mono<Void> addNewItems(String playerId, String itemClassId, ItemType itemType, int amount);

    Mono<Void> addItem(String playerId, String itemClassId, ItemType itemType);

    Mono<Void> addItems(String playerId, String itemClassId, ItemType itemType, int amount);

    Mono<Void> removeItem(String playerId, String itemId, ItemType itemType);

    Mono<Void> addProp(String playerId, String propId);

    Mono<Boolean> hasProp(String playerId, String propId);

    Mono<Void> addProps(String playerId, String propId, int amount);

    Mono<Void> addWeapon(String playerId, String weaponInstanceId);

    Mono<Void> addWeapon(String playerId, String sourceWeaponInstanceId, int amount);

    Mono<Void> addNewWeapons(String playerId, String weaponClassId, int amount);

    Mono<Void> addNewWeapons(String playerId, String weaponClassId);

    Mono<Void> addItemPackage(String playerId, ItemStack itemStack);

    Mono<Void> addItemPackages(String playerId, List<ItemStack> itemStacks);

    Mono<Boolean> hasWeapon(String playerId, String weaponInstanceId);

    Mono<Void> removeProp(String playerId, String propId);

    Mono<Void> removeProps(String playerId, String propId, int amount);

    Mono<Void> removeWeapon(String playerId, String weaponInstanceId);

    Mono<Void> addEquipmentMaterial(String playerId, String materialId, int amount);

    Mono<Void> addEquipmentMaterials(String playerId, Map<String, Integer> materials);

    Mono<Void> removeEquipmentMaterial(String playerId, String materialId, int amount);

    Mono<Void> addCharacterMaterial(String playerId, String materialId, int amount);

    Mono<Void> addCharacterMaterials(String playerId, Map<String, Integer> materials);

    Mono<Void> removeCharacterMaterial(String playerId, String materialId, int amount);

    Flux<ItemStack> getAllItemStacks(String playerId);

    /**
     * 检查玩家是否拥有指定物品实例（不区分类型）
     */
    Mono<Boolean> hasItem(String playerId, String itemId);

    /**
     * 获取指定物品实例的持有数量
     */
    Mono<Integer> getItemCount(String playerId, String itemId);

    /**
     * 获取物品实例的类型
     */
    Mono<ItemType> getItemType(String playerId, String itemId);

    /**
     * 通用移除物品（自动判断类型）
     */
    Mono<Void> removeItem(String playerId, String itemId, int amount);

    /**
     * 通用添加物品（自动判断类型）
     */
    Mono<Void> addItem(String playerId, String itemId, int amount);
}