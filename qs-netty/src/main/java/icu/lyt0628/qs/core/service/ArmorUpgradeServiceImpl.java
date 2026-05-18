package icu.lyt0628.qs.core.service;

import icu.lyt0628.qs.core.domain.facade.GenericCharacterFacade;
import icu.lyt0628.qs.core.domain.item.*;
import icu.lyt0628.qs.core.domain.service.ArmorUpgradeDomainService;
import icu.lyt0628.qs.model.item.ArmorSlot;
import icu.lyt0628.qs.model.item.ArmorType;
import icu.lyt0628.qs.model.player.PlayerInventory;
import icu.lyt0628.qs.repo.ArmorModelRepo;
import icu.lyt0628.qs.repo.ArmorRepo;
import icu.lyt0628.qs.repo.EquipmentMaterialRepo;
import icu.lyt0628.qs.repo.PlayerInventoryRepo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import top.kzre.neframework.core.Entity;
import top.kzre.negame.abstraction.player.PlayerSession;

import java.util.HashMap;
import java.util.Map;

@Service
public class ArmorUpgradeServiceImpl implements ArmorUpgradeService{
    private final PlayerInventoryRepo playerInventoryRepo;
    private final ArmorRepo armorRepo;
    private final ArmorModelRepo armorModelRepo;
    private final EquipmentMaterialRepo equipmentMaterialRepo;
    private final ArmorUpgradeDomainService armorUpgradeDomainService;
    private final GenericCharacterFacade genericCharacterFacade;

    public ArmorUpgradeServiceImpl(PlayerInventoryRepo playerInventoryRepo, ArmorRepo armorRepo, ArmorModelRepo armorModelRepo, EquipmentMaterialRepo equipmentMaterialRepo, ArmorUpgradeDomainService armorUpgradeDomainService, GenericCharacterFacade genericCharacterFacade) {
        this.playerInventoryRepo = playerInventoryRepo;
        this.armorRepo = armorRepo;
        this.armorModelRepo = armorModelRepo;
        this.equipmentMaterialRepo = equipmentMaterialRepo;
        this.armorUpgradeDomainService = armorUpgradeDomainService;
        this.genericCharacterFacade = genericCharacterFacade;
    }

    /**
     * 检查是否已经构造过armor实体，在角色身上
     * 是就获取它，否则构造一个来进行领域逻辑(这是候是获取领域接口，仅仅配合ddd服务使用)
     * 调用领域服务更新实际状态后，
     * 开启事务
     *   将domain的状态池就化到数据库，
     *   扣除代价
     * 结束事务
     */
    @Override
    public Mono<Void> upgradeArmor(Entity client, String armorId, Map<String, Integer> materials) {
        return Mono.empty();
//        PlayerSession playerData = client.getComponent(PlayerSession.class);
//        String playerId = playerData.getPlayerId();
//        String entityId = playerData.getCharacterEntityId();
//
//        // 先获取仓库，进行材料数量检查和防具归属检查（针对未装备情况）
//        return playerInventoryRepo.findById(playerId)
//                .switchIfEmpty(Mono.error(new IllegalArgumentException("Player inventory not found")))
//                .flatMap(inventory -> {
//                    // 1. 材料数量检查（假设材料存储在 props 中）
//                    Map<String, Integer> props = inventory.getProps();
//                    for (Map.Entry<String, Integer> entry : materials.entrySet()) {
//                        String materialId = entry.getKey();
//                        int required = entry.getValue();
//                        int current = props.getOrDefault(materialId, 0);
//                        if (current < required) {
//                            return Mono.error(new IllegalArgumentException("Insufficient material: " + materialId));
//                        }
//                    }
//
//                    // 2. 获取防具领域对象（已装备或未装备）
//                    Mono<Armor> armorMono;
//                    if (genericCharacterFacade.isEquipWeapon(client, entityId, armorId)) {
//                        Armor equippedArmor = genericCharacterFacade.getArmor(client, entityId, armorId);
//                        if (equippedArmor == null) {
//                            return Mono.error(new IllegalArgumentException("Equipped armor not found"));
//                        }
//                        armorMono = Mono.just(equippedArmor);
//                    } else {
//                        // 未装备的防具：检查仓库是否拥有，并从数据库获取
//                        if (!inventory.getArmors().contains(armorId)) {
//                            return Mono.error(new IllegalArgumentException("Armor not owned"));
//                        }
//                        armorMono = armorRepo.findById(armorId)
//                                .switchIfEmpty(Mono.error(new IllegalArgumentException("Armor data not found")))
//                                .flatMap(armorData ->
//                                        armorModelRepo.findById(armorData.getClassId())
//                                                .switchIfEmpty(Mono.error(new IllegalArgumentException("Armor model not found")))
//                                                .map(armorModel -> {
//                                                    int level = armorData.getLevel();
//                                                    icu.lyt0628.qs.model.item.ArmorLevel currentLevelCfg = armorModel.getLevels().get(level);
//                                                    if (currentLevelCfg == null) {
//                                                        throw new IllegalArgumentException("Invalid level config for armor: " + armorId);
//                                                    }
//                                                    return new DefaultArmor(
//                                                            armorId,
//                                                            armorData.getClassId(),
//                                                            level,
//                                                            armorData.getExp(),
//                                                            currentLevelCfg.getHealthPercent(),
//                                                            currentLevelCfg.getDefencePercent(),
//                                                            currentLevelCfg.getMagicDefencePercent(),
//                                                            ArmorType.HELMET,
//                                                            ArmorSlot.HEAD
//                                                    );
//                                                })
//                                );
//                    }
//
//                    // 3. 获取完整的等级配置
//                    Mono<ArmorLevelCfg> levelCfgMono = armorMono.flatMap(armor ->
//                            armorModelRepo.findById(armor.getClassId())
//                                    .switchIfEmpty(Mono.error(new IllegalArgumentException("Armor model not found")))
//                                    .map(armorModel -> {
//                                        var levelMapDomain = new HashMap<Integer, ArmorLevel>();
//                                        for (icu.lyt0628.qs.model.item.ArmorLevel level : armorModel.getLevels()) {
//                                            levelMapDomain.put(level.getLevel(), new ArmorLevelImpl(
//                                                    level.getExp(),
//                                                    level.getHealthPercent(),
//                                                    level.getDefencePercent(),
//                                                    level.getMagicDefencePercent()
//                                            ));
//                                        }
//                                        return new ArmorLevelCfgImpl(levelMapDomain);
//                                    })
//                    );
//
//                    // 4. 转换材料为领域对象
//                    Mono<Map<EquipmentMaterial, Integer>> materialDomainsMono =
//                            Flux.fromIterable(materials.entrySet())
//                                    .flatMap(entry -> {
//                                        String materialId = entry.getKey();
//                                        int requiredCount = entry.getValue();
//                                        return equipmentMaterialRepo.findById(materialId)
//                                                .switchIfEmpty(Mono.error(new IllegalArgumentException("Material not found: " + materialId)))
//                                                .map(materialModel -> {
//                                                    EquipmentMaterial materialDomain = new EquipmentMaterialImpl(
//                                                            materialModel.getClassId(),
//                                                            materialModel.getExp()
//                                                    );
//                                                    return Map.entry(materialDomain, requiredCount);
//                                                });
//                                    })
//                                    .collectMap(Map.Entry::getKey, Map.Entry::getValue);
//
//                    // 5. 并行获取所需数据，调用领域服务，然后持久化
//                    return Mono.zip(armorMono, levelCfgMono, materialDomainsMono)
//                            .flatMap(tuple -> {
//                                Armor armor = tuple.getT1();
//                                ArmorLevelCfg levelCfg = tuple.getT2();
//                                Map<EquipmentMaterial, Integer> materialDomains = tuple.getT3();
//
//                                // 领域服务执行升级规则，可能抛出异常
//                                armorUpgradeDomainService.upgrade(armor, materialDomains, levelCfg);
//
//                                // 持久化（传入 inventory 对象，避免重复查询）
//                                return doUpgradeArmor(inventory, armor, materials);
//                            });
//                })
//                .then();
    }

    /**
     * 把domain 的状态持久到数据库中，并扣除升级代价
     * 如果事务成功，返回 Mono<true>, 否则 false
     */
    @Transactional
    private Mono<Boolean> doUpgradeArmor(PlayerInventory inventory, Armor armor, Map<String, Integer> materials) {
        Map<String, Integer> materialData = inventory.getEquipmentMaterials();
        Map<String, Integer> updated = new HashMap<>(materialData);
        for (Map.Entry<String, Integer> entry : materials.entrySet()) {
            String materialId = entry.getKey();
            int required = entry.getValue();
            int current = materialData.getOrDefault(materialId, 0);
            int newValue = current - required;
            if (newValue < 0) {
                // 材料不足，抛出异常导致事务回滚
                return Mono.error(new IllegalArgumentException("Insufficient material: " + materialId));
            }
            updated.put(materialId, newValue);
        }
        inventory.setEquipmentMaterials(updated);
        return playerInventoryRepo.save(inventory)
                .flatMap(savedInventory -> armorRepo.findById(armor.getId()))
                .switchIfEmpty(Mono.error(new IllegalArgumentException("Armor not found")))
                .flatMap(armorData -> {
                    armorData.setLevel(armor.getLevel());
                    armorData.setExp(armor.getExp());
                    return armorRepo.save(armorData);
                })
                .thenReturn(true);
    }
}
