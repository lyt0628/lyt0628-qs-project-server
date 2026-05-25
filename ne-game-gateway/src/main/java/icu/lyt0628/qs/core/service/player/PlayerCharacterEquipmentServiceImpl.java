package icu.lyt0628.qs.core.service.player;

import icu.lyt0628.qs.model.character.GenericCharacterEquipment;
import icu.lyt0628.qs.model.item.ArmorSlot;
import icu.lyt0628.qs.repo.ArmorRepo;
import icu.lyt0628.qs.repo.PlayerCharacterRepo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import top.kzre.neframework.core.Entity;
import top.kzre.negame.gateway.util.ClientEntityUtils;

import java.util.Optional;

@Slf4j
@Service
public class PlayerCharacterEquipmentServiceImpl implements PlayerCharacterEquipmentService {

    private final PlayerCharacterRepo playerCharacterRepo;
    private final PlayerCharacterService playerCharacterService;
    private final PlayerInventoryService playerInventoryService;
    private final ArmorRepo armorRepo;

    public PlayerCharacterEquipmentServiceImpl(PlayerCharacterRepo playerCharacterRepo,
                                               PlayerCharacterService playerCharacterService,
                                               PlayerInventoryService playerInventoryService,
                                               ArmorRepo armorRepo) {
        this.playerCharacterRepo = playerCharacterRepo;
        this.playerCharacterService = playerCharacterService;
        this.playerInventoryService = playerInventoryService;
        this.armorRepo = armorRepo;
    }

    @Override
    public Mono<Void> setArmorSlot(Entity client, ArmorSlot slot, String armorId) {
        String characterId = "samurai"; // 暂时硬编码为samurai

        return setCharacterArmor(client, slot, characterId, armorId);
    }

    @Override
    public Mono<Void> setCharacterArmor(Entity client, ArmorSlot slot, String characterId, String armorId) {
        Optional<String> playerIdOpt = ClientEntityUtils.findPlayerId(client);
        if (playerIdOpt.isEmpty()) {
            return Mono.error(new IllegalArgumentException());
        }
        String playerId = playerIdOpt.get();

        log.info("[ArmorSlot] setArmorSlot requested: playerId={}, characterId={}, slot={}, armorId={}",
                playerId, characterId, slot, armorId);

        // 1. 校验防具合法性（若 armorId 非空）
        Mono<Boolean> armorValidMono = (armorId == null)
                ? Mono.just(true)   // 卸下无需校验
                : armorRepo.findById(armorId)
                .hasElement()
                .flatMap(exists -> {
                    if (!exists) {
                        return Mono.error(new IllegalArgumentException("Armor not found: " + armorId));
                    }
                    return playerInventoryService.hasItem(playerId, armorId);
                })
                .flatMap(has -> {
                    if (!has) {
                        return Mono.error(new IllegalArgumentException("Player does not own armor: " + armorId));
                    }
                    return Mono.just(true);
                });

        // 2. 查找或创建 PlayerCharacter（委托给专用服务）
        return armorValidMono
                .then(playerCharacterService.getOrCreatePlayerCharacter(playerId, characterId))
                .flatMap(pc -> {
                    // 3. 更新装备槽位
                    GenericCharacterEquipment equipment = pc.getEquipment();
                    if (equipment == null) {
                        equipment = new GenericCharacterEquipment();
                        pc.setEquipment(equipment);
                    }

                    switch (slot) {
                        case HEAD -> equipment.setHeadArmorId(armorId);
                        case Chest -> equipment.setBodyArmorId(armorId);
                        case LEGS -> equipment.setLegArmorId(armorId);
                        case FEET -> equipment.setFootArmorId(armorId);
                        default -> {
                            log.error("[ArmorSlot] Unsupported armor slot: {}", slot);
                            return Mono.error(new IllegalArgumentException("Unsupported armor slot: " + slot));
                        }
                    }
                    log.debug("[ArmorSlot] Set {} to {} for character {}", slot, armorId, characterId);

                    // 4. 保存角色装备数据
                    return playerCharacterRepo.save(pc);
                })
                .doOnSuccess(pc -> log.info("[ArmorSlot] Successfully updated armor slot: playerId={}, characterId={}, slot={}, armorId={}",
                        playerId, characterId, slot, armorId))
                .doOnError(e -> log.error("[ArmorSlot] Failed to set armor slot: playerId={}, characterId={}, slot={}, armorId={}",
                        playerId, characterId, slot, armorId, e))
                .then();
    }
}