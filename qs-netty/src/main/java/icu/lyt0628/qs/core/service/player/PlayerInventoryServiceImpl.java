package icu.lyt0628.qs.core.service.player;

import icu.lyt0628.qs.core.model.ItemStack;
import icu.lyt0628.qs.model.item.ItemType;
import icu.lyt0628.qs.model.item.Weapon;
import icu.lyt0628.qs.repo.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class PlayerInventoryServiceImpl implements PlayerInventoryService {

    private final PlayerInventoryRepo playerInventoryRepo;
    private final WeaponRepo weaponRepo;
    private final WeaponModelRepo weaponModelRepo;
    private final PropModelRepo propModelRepo;
    private final ArmorModelRepo armorModelRepo;
    private final ArmorRepo armorRepo;

    public PlayerInventoryServiceImpl(PlayerInventoryRepo playerInventoryRepo,
                                      WeaponRepo weaponRepo,
                                      WeaponModelRepo weaponModelRepo,
                                      PropModelRepo propModelRepo, ArmorModelRepo armorModelRepo, ArmorRepo armorRepo) {
        this.playerInventoryRepo = playerInventoryRepo;
        this.weaponRepo = weaponRepo;
        this.weaponModelRepo = weaponModelRepo;
        this.propModelRepo = propModelRepo;
        this.armorModelRepo = armorModelRepo;
        this.armorRepo = armorRepo;
    }



    @Override
    public Mono<Void> addNewItem(String playerId, String itemClassId, ItemType itemType) {
        return addNewItems(playerId, itemClassId, itemType, 1);
    }

    @Override
    public Mono<Void> addNewItems(String playerId, String itemClassId, ItemType itemType, int amount) {
        if (amount <= 0) {
            return Mono.empty();
        }
        return switch (itemType) {
            case PROP -> addProps(playerId, itemClassId, amount);
            case WEAPON -> addNewWeapons(playerId, itemClassId, amount);
            case CHARACTER_MATERIAL -> addCharacterMaterial(playerId, itemClassId, amount);
            case EQUIPMENT_MATERIAL -> addEquipmentMaterial(playerId, itemClassId, amount);
            default -> Mono.error(new IllegalArgumentException("Unsupported item type: " + itemType));
        };
    }

    @Override
    public Mono<Void> addItem(String playerId, String itemClassId, ItemType itemType) {
        return addItems(playerId, itemClassId, itemType, 1);
    }


    @Override
    public Mono<Void> addItems(String playerId, String itemClassId, ItemType itemType, int amount) {
        if (amount <= 0) {
            return Mono.empty();
        }
        return switch (itemType) {
            case PROP -> addProps(playerId, itemClassId, amount);
            case WEAPON -> addWeapon(playerId, itemClassId, amount);
            case CHARACTER_MATERIAL -> addCharacterMaterial(playerId, itemClassId, amount);
            case EQUIPMENT_MATERIAL -> addEquipmentMaterial(playerId, itemClassId, amount);
            default -> Mono.error(new IllegalArgumentException("Unsupported item type: " + itemType));
        };
    }

    @Override
    public Mono<Void> removeItem(String playerId, String itemClassId, ItemType itemType) {
        return switch (itemType) {
            case PROP -> removeProp(playerId, itemClassId);
            case WEAPON -> removeWeapon(playerId, itemClassId);
            case CHARACTER_MATERIAL -> removeCharacterMaterial(playerId, itemClassId, 1);
            case EQUIPMENT_MATERIAL -> removeEquipmentMaterial(playerId, itemClassId, 1);
            default -> Mono.error(new IllegalArgumentException("Unsupported item type: " + itemType));
        };
    }

    @Override
    public Mono<Void> addProp(String playerId, String propId){
        return addProps(playerId, propId, 1);
    }

    @Override
    public Mono<Boolean> hasProp(String playerId, String propId) {
        return playerInventoryRepo.findById(playerId)
                .map(inventory -> inventory.getProps().getOrDefault(propId, 0) > 0)
                .defaultIfEmpty(false);
    }

    @Override
    public Mono<Void> addProps(String playerId, String propId, int amount) {
        if (amount <= 0) {
            return Mono.empty();
        }
        return playerInventoryRepo.findById(playerId)
                .switchIfEmpty(Mono.error(new IllegalArgumentException("Player inventory not found: " + playerId)))
                .flatMap(inventory -> {
                    Map<String, Integer> props = inventory.getProps();
                    int newCount = props.getOrDefault(propId, 0) + amount;
                    props.put(propId, newCount);
                    inventory.setProps(props);
                    return playerInventoryRepo.save(inventory);
                })
                .then();
    }

    @Override
    public Mono<Void> addWeapon(String playerId, String weaponInstanceId){
        return addWeapon(playerId, weaponInstanceId, 1);
    }

    @Override
    public Mono<Void> addWeapon(String playerId, String sourceWeaponInstanceId, int amount) {
        if (amount <= 0) {
            return Mono.empty();
        }
        return weaponRepo.findById(sourceWeaponInstanceId)
                .switchIfEmpty(Mono.error(new IllegalArgumentException("Weapon instance not found: " + sourceWeaponInstanceId)))
                .flatMapMany(sourceWeapon -> Flux.range(0, amount)
                        .map(i -> {
                            Weapon clone = new Weapon();
                            clone.setId(null);
                            clone.setClassId(sourceWeapon.getClassId());
                            clone.setLevel(sourceWeapon.getLevel());
                            clone.setExp(sourceWeapon.getExp());
                            return clone;
                        }))
                .flatMap(weaponRepo::save)
                .collectList()
                .flatMap(savedWeapons -> {
                    List<String> newWeaponIds = savedWeapons.stream()
                            .map(Weapon::getId)
                            .toList();
                    return playerInventoryRepo.findById(playerId)
                            .switchIfEmpty(Mono.error(new IllegalArgumentException("Player inventory not found: " + playerId)))
                            .flatMap(inventory -> {
                                inventory.getWeapons().addAll(newWeaponIds);
                                return playerInventoryRepo.save(inventory);
                            });
                })
                .then();
    }


    @Override
    public Mono<Void> addNewWeapons(String playerId, String weaponClassId, int amount) {
        if (amount <= 0) {
            return Mono.empty();
        }
        // 先获取武器模型（只查一次）
        return weaponModelRepo.findById(weaponClassId)
                .switchIfEmpty(Mono.error(new IllegalArgumentException("Weapon model not found: " + weaponClassId)))
                .flatMapMany(weaponModel -> {
                    // 生成 amount 个新武器实例（每个都从模型创建）
                    return Flux.range(0, amount)
                            .map(i -> {
                                Weapon newWeapon = new Weapon();
                                newWeapon.setId(null);
                                newWeapon.setClassId(weaponClassId);
                                newWeapon.setLevel(1);
                                newWeapon.setExp(0);
                                return newWeapon;
                            });
                })
                .flatMap(weaponRepo::save)  // 保存每个武器，返回保存后的实体
                .collectList()             // 收集所有保存后的武器ID列表
                .flatMap(savedWeapons -> {
                    List<String> newWeaponIds = savedWeapons.stream()
                            .map(Weapon::getId)
                            .toList();
                    // 更新玩家背包：将新武器ID加入武器列表
                    return playerInventoryRepo.findById(playerId)
                            .switchIfEmpty(Mono.error(new IllegalArgumentException("Player inventory not found: " + playerId)))
                            .flatMap(inventory -> {
                                inventory.getWeapons().addAll(newWeaponIds);
                                return playerInventoryRepo.save(inventory);
                            });
                })
                .then();
    }

    @Override
    public Mono<Void> addNewWeapons(String playerId, String weaponClassId) {
        return addNewWeapons(playerId, weaponClassId, 1);
    }

    @Override
    public Mono<Void> addItemPackage(String playerId, ItemStack itemStack) {
        if (itemStack == null || itemStack.isEmpty()) {
            return Mono.empty();
        }
        if(StringUtils.isNotBlank(itemStack.itemId())){
            return addItems(playerId, itemStack.itemId(), itemStack.itemType(), itemStack.amount());
        }
        else if(StringUtils.isNotBlank(itemStack.classId())) {
            return addNewItems(playerId, itemStack.itemId(), itemStack.itemType(), itemStack.amount());
        }else {
            throw new IllegalArgumentException();
        }
    }

    @Override
    public Mono<Void> addItemPackages(String playerId, List<ItemStack> itemStacks) {
        if (itemStacks == null || itemStacks.isEmpty()) {
            return Mono.empty();
        }
        // 顺序执行每个包，保证执行顺序；若希望并行可使用 Flux.concat 但需注意事务一致性
        return Flux.fromIterable(itemStacks)
                .concatMap(pkg -> addItemPackage(playerId, pkg))
                .then();
    }

    @Override
    public Mono<Boolean> hasWeapon(String playerId, String weaponInstanceId) {
        return playerInventoryRepo.findById(playerId)
                .map(inventory -> inventory.getWeapons().contains(weaponInstanceId))
                .defaultIfEmpty(false);
    }


    @Override
    public Mono<Void> removeProp(String playerId, String propId) {
        return removeProps(playerId, propId, 1);
    }

    @Override
    public Mono<Void> removeProps(String playerId, String propId, int amount) {
        if (amount <= 0) {
            return Mono.empty();
        }
        return playerInventoryRepo.findById(playerId)
                .switchIfEmpty(Mono.error(new IllegalArgumentException("Player inventory not found: " + playerId)))
                .flatMap(inventory -> {
                    Map<String, Integer> props = inventory.getProps();
                    Integer current = props.getOrDefault(propId, 0);
                    if (current < amount) {
                        return Mono.error(new IllegalArgumentException(
                                "Insufficient props: " + propId + ", need " + amount + " but only " + current));
                    }
                    int newCount = current - amount;
                    if (newCount == 0) {
                        props.remove(propId);
                    } else {
                        props.put(propId, newCount);
                    }
                    inventory.setProps(props);
                    return playerInventoryRepo.save(inventory);
                })
                .then();
    }

    @Override
    public Mono<Void> removeWeapon(String playerId, String weaponInstanceId) {
        // 先检查武器实例是否存在，然后删除，最后从玩家背包中移除
        return weaponRepo.findById(weaponInstanceId)
                .switchIfEmpty(Mono.error(new IllegalArgumentException("Weapon instance not found: " + weaponInstanceId)))
                .then(weaponRepo.deleteById(weaponInstanceId))
                .then(playerInventoryRepo.findById(playerId))
                .switchIfEmpty(Mono.error(new IllegalArgumentException("Player inventory not found: " + playerId)))
                .flatMap(inventory -> {
                    List<String> weapons = inventory.getWeapons();
                    weapons.remove(weaponInstanceId);
                    inventory.setWeapons(weapons);
                    return playerInventoryRepo.save(inventory);
                })
                .then();
    }


    // ==================== 装备材料相关 ====================
    @Override
    public Mono<Void> addEquipmentMaterial(String playerId, String materialId, int amount) {
        if (amount <= 0) {
            return Mono.empty();
        }
        return playerInventoryRepo.findById(playerId)
                .switchIfEmpty(Mono.error(new IllegalArgumentException("Player inventory not found: " + playerId)))
                .flatMap(inventory -> {
                    Map<String, Integer> materials = inventory.getEquipmentMaterials();
                    materials.put(materialId, materials.getOrDefault(materialId, 0) + amount);
                    inventory.setEquipmentMaterials(materials);
                    return playerInventoryRepo.save(inventory);
                })
                .then();
    }

    @Override
    public Mono<Void> addEquipmentMaterials(String playerId, Map<String, Integer> materials) {
        if (materials == null || materials.isEmpty()) {
            return Mono.empty();
        }
        return playerInventoryRepo.findById(playerId)
                .switchIfEmpty(Mono.error(new IllegalArgumentException("Player inventory not found: " + playerId)))
                .flatMap(inventory -> {
                    Map<String, Integer> existing = inventory.getEquipmentMaterials();
                    materials.forEach((id, amt) -> {
                        if (amt > 0) {
                            existing.put(id, existing.getOrDefault(id, 0) + amt);
                        }
                    });
                    inventory.setEquipmentMaterials(existing);
                    return playerInventoryRepo.save(inventory);
                })
                .then();
    }

    @Override
    public Mono<Void> removeEquipmentMaterial(String playerId, String materialId, int amount) {
        if (amount <= 0) {
            return Mono.empty();
        }
        return playerInventoryRepo.findById(playerId)
                .switchIfEmpty(Mono.error(new IllegalArgumentException("Player inventory not found: " + playerId)))
                .flatMap(inventory -> {
                    Map<String, Integer> materials = inventory.getEquipmentMaterials();
                    Integer current = materials.getOrDefault(materialId, 0);
                    if (current < amount) {
                        return Mono.error(new IllegalArgumentException(
                                "Insufficient equipment material: " + materialId));
                    }
                    int newCount = current - amount;
                    if (newCount == 0) {
                        materials.remove(materialId);
                    } else {
                        materials.put(materialId, newCount);
                    }
                    inventory.setEquipmentMaterials(materials);
                    return playerInventoryRepo.save(inventory);
                })
                .then();
    }

    // ==================== 角色材料相关 ====================
    @Override
    public Mono<Void> addCharacterMaterial(String playerId, String materialId, int amount) {
        if (amount <= 0) {
            return Mono.empty();
        }
        return playerInventoryRepo.findById(playerId)
                .switchIfEmpty(Mono.error(new IllegalArgumentException("Player inventory not found: " + playerId)))
                .flatMap(inventory -> {
                    Map<String, Integer> materials = inventory.getCharacterMaterials();
                    materials.put(materialId, materials.getOrDefault(materialId, 0) + amount);
                    inventory.setCharacterMaterials(materials);
                    return playerInventoryRepo.save(inventory);
                })
                .then();
    }

    @Override
    public Mono<Void> addCharacterMaterials(String playerId, Map<String, Integer> materials) {
        if (materials == null || materials.isEmpty()) {
            return Mono.empty();
        }
        return playerInventoryRepo.findById(playerId)
                .switchIfEmpty(Mono.error(new IllegalArgumentException("Player inventory not found: " + playerId)))
                .flatMap(inventory -> {
                    Map<String, Integer> existing = inventory.getCharacterMaterials();
                    materials.forEach((id, amt) -> {
                        if (amt > 0) {
                            existing.put(id, existing.getOrDefault(id, 0) + amt);
                        }
                    });
                    inventory.setCharacterMaterials(existing);
                    return playerInventoryRepo.save(inventory);
                })
                .then();
    }

    @Override
    public Mono<Void> removeCharacterMaterial(String playerId, String materialId, int amount) {
        if (amount <= 0) {
            return Mono.empty();
        }
        return playerInventoryRepo.findById(playerId)
                .switchIfEmpty(Mono.error(new IllegalArgumentException("Player inventory not found: " + playerId)))
                .flatMap(inventory -> {
                    Map<String, Integer> materials = inventory.getCharacterMaterials();
                    Integer current = materials.getOrDefault(materialId, 0);
                    if (current < amount) {
                        return Mono.error(new IllegalArgumentException(
                                "Insufficient character material: " + materialId));
                    }
                    int newCount = current - amount;
                    if (newCount == 0) {
                        materials.remove(materialId);
                    } else {
                        materials.put(materialId, newCount);
                    }
                    inventory.setCharacterMaterials(materials);
                    return playerInventoryRepo.save(inventory);
                })
                .then();
    }

    @Override
    public Flux<ItemStack> getAllItemStacks(String playerId) {
        return playerInventoryRepo.findById(playerId)
                .flatMapMany(playerInventory -> {
                    List<String> weapons = playerInventory.getWeapons();
                    List<String> armors = playerInventory.getArmors();
                    Map<String, Integer> props = playerInventory.getProps();

                    // 武器：仅查询实例文档获取 classId，不再验证模型是否存在
                    Flux<ItemStack> weaponFlux = Flux.fromIterable(weapons)
                            .flatMap(weaponInstanceId -> weaponRepo.findById(weaponInstanceId)
                                    .map(weapon -> new ItemStack(
                                            weaponInstanceId,
                                            weapon.getClassId(),
                                            ItemType.WEAPON,
                                            1, null))
                                    // 若实例意外不存在，记录警告并跳过
                                    .switchIfEmpty(Mono.defer(() -> {
                                        log.warn("Weapon instance not found: {} for player: {}", weaponInstanceId, playerId);
                                        return Mono.empty();
                                    }))
                            );

                    // 道具：直接根据 map 构建，propId 即 classId，无需查库
                    Flux<ItemStack> propFlux = Flux.fromIterable(props.entrySet())
                            .map(entry -> new ItemStack(
                                    entry.getKey(),
                                    entry.getKey(),
                                    ItemType.PROP,
                                    entry.getValue(), null));

                    // 防具：同武器逻辑
                    Flux<ItemStack> armorFlux = Flux.fromIterable(armors)
                            .flatMap(armorInstanceId -> armorRepo.findById(armorInstanceId)
                                    .flatMap(armor -> armorModelRepo.findById(armor.getClassId())
                                            .map(armorModel -> new ItemStack(
                                                    armorInstanceId,
                                                    armor.getClassId(),
                                                    ItemType.ARMOR,
                                                    1, armorModel.getSlot())))
                                    .switchIfEmpty(Mono.defer(() -> {
                                        log.warn("Armor instance not found: {} for player: {}", armorInstanceId, playerId);
                                        return Mono.empty();
                                    }))
                            );

                    return Flux.concat(weaponFlux, propFlux, armorFlux);
                });
    }


    @Override
    public Mono<Boolean> hasItem(String playerId, String itemId) {
        return getItemCount(playerId, itemId)
                .map(count -> count > 0)
                .defaultIfEmpty(false);
    }

    @Override
    public Mono<Integer> getItemCount(String playerId, String itemId) {
        return playerInventoryRepo.findById(playerId)
                .flatMap(inventory -> {
                    // 先检查道具
                    if (inventory.getProps().containsKey(itemId)) {
                        return Mono.just(inventory.getProps().get(itemId));
                    }
                    // 再检查武器（武器实例不可堆叠，存在即为1）
                    if (inventory.getWeapons().contains(itemId)) {
                        return Mono.just(1);
                    }
                    // 检查防具
                    if(inventory.getArmors().contains(itemId)){
                        return Mono.just(1);
                    }
                    // 检查装备材料
                    if (inventory.getEquipmentMaterials().containsKey(itemId)) {
                        return Mono.just(inventory.getEquipmentMaterials().get(itemId));
                    }
                    // 检查角色材料
                    if (inventory.getCharacterMaterials().containsKey(itemId)) {
                        return Mono.just(inventory.getCharacterMaterials().get(itemId));
                    }
                    return Mono.just(0);
                })
                .defaultIfEmpty(0);
    }

    @Override
    public Mono<ItemType> getItemType(String playerId, String itemId) {
        // 注意：这里的逻辑仅依赖数据库存在性，不依赖玩家背包，因为物品类型是静态的
        // 优先判断武器实例
        return weaponRepo.findById(itemId)
                .map(weapon -> ItemType.WEAPON)
                // 如果武器库中没有，再判断是否是道具模型
                .switchIfEmpty(propModelRepo.findById(itemId)
                        .map(prop -> ItemType.PROP))
                // 如果还没找到，尝试装备材料或角色材料（需要对应的repo，此处假设存在，若没有则忽略）
                // 此处可根据项目实际情况扩展
                .switchIfEmpty(Mono.error(new IllegalArgumentException("Item not found: " + itemId)));
    }

    @Override
    public Mono<Void> removeItem(String playerId, String itemId, int amount) {
        if (amount <= 0) {
            return Mono.empty();
        }
        return getItemType(playerId, itemId)
                .flatMap(itemType -> {
                    switch (itemType) {
                        case PROP:
                            return removeProps(playerId, itemId, amount);
                        case WEAPON:
                            if (amount != 1) {
                                return Mono.error(new IllegalArgumentException("Weapon can only be removed one at a time"));
                            }
                            return removeWeapon(playerId, itemId);
                        case EQUIPMENT_MATERIAL:
                            return removeEquipmentMaterial(playerId, itemId, amount);
                        case CHARACTER_MATERIAL:
                            return removeCharacterMaterial(playerId, itemId, amount);
                        default:
                            return Mono.error(new IllegalArgumentException("Unsupported item type: " + itemType));
                    }
                });
    }

    @Override
    public Mono<Void> addItem(String playerId, String itemId, int amount) {
        if (amount <= 0) {
            return Mono.empty();
        }
        return getItemType(playerId, itemId)
                .flatMap(itemType -> {
                    switch (itemType) {
                        case PROP:
                            return addProps(playerId, itemId, amount);
                        case WEAPON:
                            // 武器实例只能添加1个，若需添加多个相同武器，应调用 addWeapon(playerId, sourceWeaponInstanceId, amount)
                            if (amount != 1) {
                                return Mono.error(new IllegalArgumentException("Use addWeapon with source instance to add multiple weapons"));
                            }
                            return addWeapon(playerId, itemId);
                        case EQUIPMENT_MATERIAL:
                            return addEquipmentMaterial(playerId, itemId, amount);
                        case CHARACTER_MATERIAL:
                            return addCharacterMaterial(playerId, itemId, amount);
                        default:
                            return Mono.error(new IllegalArgumentException("Unsupported item type: " + itemType));
                    }
                });
    }
}