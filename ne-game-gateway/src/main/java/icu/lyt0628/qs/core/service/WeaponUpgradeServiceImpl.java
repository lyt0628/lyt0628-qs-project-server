package icu.lyt0628.qs.core.service;

import icu.lyt0628.qs.core.domain.facade.GenericCharacterFacade;
import icu.lyt0628.qs.core.domain.item.*;
import icu.lyt0628.qs.core.domain.service.WeaponUpgradeDomainService;
import icu.lyt0628.qs.model.item.WeaponLevel;
import icu.lyt0628.qs.model.player.PlayerInventory;
import icu.lyt0628.qs.repo.EquipmentMaterialRepo;
import icu.lyt0628.qs.repo.PlayerInventoryRepo;
import icu.lyt0628.qs.repo.WeaponModelRepo;
import icu.lyt0628.qs.repo.WeaponRepo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.reactive.TransactionalOperator;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import top.kzre.neframework.core.Entity;
import top.kzre.negame.abstraction.player.PlayerSession;

import java.util.HashMap;
import java.util.Map;

@Service
public class WeaponUpgradeServiceImpl implements WeaponUpgradeService {

    private final PlayerInventoryRepo playerInventoryRepo;
    private final WeaponRepo weaponRepo;
    private final WeaponModelRepo weaponModelRepo;
    private final EquipmentMaterialRepo equipmentMaterialRepo;
    private final WeaponUpgradeDomainService weaponUpgradeDomainService;
    private final GenericCharacterFacade genericCharacterFacade;
    private final TransactionalOperator transactionalOperator;

    public WeaponUpgradeServiceImpl(PlayerInventoryRepo playerInventoryRepo,
                                    WeaponRepo weaponRepo,
                                    WeaponModelRepo weaponModelRepo,
                                    EquipmentMaterialRepo equipmentMaterialRepo,
                                    WeaponUpgradeDomainService weaponUpgradeDomainService,
                                    GenericCharacterFacade genericCharacterFacade,
                                    TransactionalOperator transactionalOperator) {
        this.playerInventoryRepo = playerInventoryRepo;
        this.weaponRepo = weaponRepo;
        this.weaponModelRepo = weaponModelRepo;
        this.equipmentMaterialRepo = equipmentMaterialRepo;
        this.weaponUpgradeDomainService = weaponUpgradeDomainService;
        this.genericCharacterFacade = genericCharacterFacade;
        this.transactionalOperator = transactionalOperator;
    }

    @Override
    public Mono<Void> upgradeWeapon(Entity client, String weaponId, Map<String, Integer> materials) {
        return Mono.empty();
//        PlayerSession playerData = client.getComponent(PlayerSession.class);
//        String playerId = playerData.getPlayerId();
//        String entityId = playerData.getCharacterEntityId();
//
//        return playerInventoryRepo.findById(playerId)
//                .switchIfEmpty(Mono.error(new IllegalArgumentException("Player inventory not found")))
//                .flatMap(inventory -> validateMaterials(inventory, materials)
//                        .then(buildWeaponMono(client, entityId, weaponId, inventory))
//                        .flatMap(weapon -> buildUpgradeContext(weapon, materials))
//                        .flatMap(context -> executeUpgradeAndPersist(inventory, context))
//                )
//                .then();
    }

    // ---------- 私有辅助方法 ----------

    private Mono<Void> validateMaterials(PlayerInventory inventory, Map<String, Integer> materials) {
        Map<String, Integer> props = inventory.getProps();
        for (Map.Entry<String, Integer> entry : materials.entrySet()) {
            String materialId = entry.getKey();
            int required = entry.getValue();
            int current = props.getOrDefault(materialId, 0);
            if (current < required) {
                return Mono.error(new IllegalArgumentException("Insufficient material: " + materialId));
            }
        }
        return Mono.empty();
    }

    private Mono<Weapon> buildWeaponMono(Entity client, String entityId, String weaponId, PlayerInventory inventory) {
        if (genericCharacterFacade.isEquipWeapon(client, entityId, weaponId)) {
            Weapon equipped = genericCharacterFacade.getWeapon(client, entityId, weaponId);
            if (equipped == null) {
                return Mono.error(new IllegalArgumentException("Equipped weapon not found"));
            }
            return Mono.just(equipped);
        }

        if (!inventory.getWeapons().contains(weaponId)) {
            return Mono.error(new IllegalArgumentException("Weapon not owned"));
        }

        return weaponRepo.findById(weaponId)
                .switchIfEmpty(Mono.error(new IllegalArgumentException("Weapon data not found")))
                .zipWhen(weaponData -> weaponModelRepo.findById(weaponData.getClassId())
                        .switchIfEmpty(Mono.error(new IllegalArgumentException("Weapon model not found")))
                )
                .map(tuple -> {
                    var weaponData = tuple.getT1();
                    var weaponModel = tuple.getT2();
                    WeaponLevel level = weaponModel.getLevels().get(weaponData.getLevel());
                    return new DefaultWeapon(
                            weaponId,
                            new WeaponModel(
                                    weaponModel.getClassId(),
                                    weaponModel.getType(),
                                    level.getAttackPower(),
                                    level.getAttackPercent(),
                                    level.getMagicPower(),
                                    level.getMagicPercent(),
                                    level.getCriticalRate(),
                                    weaponData.getLevel(),
                                    weaponData.getExp()
                            )
                    );
                });
    }

    private Mono<UpgradeContext> buildUpgradeContext(Weapon weapon, Map<String, Integer> materials) {
        Mono<WeaponLevelCfg> levelCfgMono = fetchWeaponLevelCfg(weapon.getClassId());
        Mono<Map<EquipmentMaterial, Integer>> materialDomainsMono = convertMaterialsToDomains(materials);
        return Mono.zip(levelCfgMono, materialDomainsMono)
                .map(tuple -> new UpgradeContext(weapon, tuple.getT1(), tuple.getT2(), materials));
    }

    private Mono<WeaponLevelCfg> fetchWeaponLevelCfg(String classId) {
        return weaponModelRepo.findById(classId)
                .switchIfEmpty(Mono.error(new IllegalArgumentException("Weapon model not found")))
                .map(model -> {
                    Map<Integer, icu.lyt0628.qs.core.domain.item.WeaponLevel> levelMap = new HashMap<>();
                    for (WeaponLevel entry : model.getLevels()) {
                        levelMap.put(entry.getLevel(), new WeaponLevelImpl(
                                entry.getExp(),
                                entry.getAttackPower(),
                                entry.getAttackPercent(),
                                entry.getMagicPower(),
                                entry.getMagicPercent(),
                                entry.getCriticalRate()
                        ));
                    }
                    return new WeaponLevelCfgImpl(levelMap);
                });
    }

    private Mono<Map<EquipmentMaterial, Integer>> convertMaterialsToDomains(Map<String, Integer> materials) {
        return Flux.fromIterable(materials.entrySet())
                .flatMap(entry -> equipmentMaterialRepo.findById(entry.getKey())
                        .switchIfEmpty(Mono.error(new IllegalArgumentException("Material not found: " + entry.getKey())))
                        .map(materialModel -> Map.entry(
                                new EquipmentMaterialImpl(materialModel.getClassId(), materialModel.getExp()),
                                entry.getValue()
                        ))
                )
                .collectMap(Map.Entry::getKey, Map.Entry::getValue);
    }

    /**
     * 事务包裹：领域服务升级 + 材料扣减 + 数据持久化
     */
    private Mono<Void> executeUpgradeAndPersist(PlayerInventory inventory, UpgradeContext context) {
        return transactionalOperator.transactional(
                Mono.defer(() -> {
                    // 领域服务执行升级（可能修改武器等级、经验等）
                    weaponUpgradeDomainService.upgrade(context.weapon, context.materialDomains, context.levelCfg);

                    // 扣减材料
                    Map<String, Integer> props = inventory.getProps();
                    Map<String, Integer> updatedProps = new HashMap<>(props);
                    for (Map.Entry<String, Integer> entry : context.originalMaterials.entrySet()) {
                        String materialId = entry.getKey();
                        int required = entry.getValue();
                        int current = props.getOrDefault(materialId, 0);
                        updatedProps.put(materialId, current - required);
                    }
                    inventory.setProps(updatedProps);

                    // 持久化仓库和武器
                    return playerInventoryRepo.save(inventory)
                            .then(weaponRepo.findById(context.weapon.getId()))
                            .switchIfEmpty(Mono.error(new IllegalArgumentException("Weapon not found")))
                            .flatMap(weaponData -> {
                                weaponData.setLevel(context.weapon.getLevel());
                                weaponData.setExp(context.weapon.getExp());
                                return weaponRepo.save(weaponData);
                            })
                            .then();
                })
        );
    }

    /**
     * @param originalMaterials 用于持久化时扣减材料
     */ // ---------- 内部上下文类 ----------
        private record UpgradeContext(Weapon weapon, WeaponLevelCfg levelCfg,
                                      Map<EquipmentMaterial, Integer> materialDomains,
                                      Map<String, Integer> originalMaterials) {
    }
}