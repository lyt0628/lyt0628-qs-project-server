package icu.lyt0628.qs.service;

import icu.lyt0628.qs.model.player.PlayerEquipment;
import icu.lyt0628.qs.repo.PlayerEquipmentRepo;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.concurrent.Callable;

@Service
public class PlayerEquipmentServiceImpl implements PlayerEquipmentService{
    private final PlayerEquipmentRepo playerEquipmentRepo;

    public PlayerEquipmentServiceImpl(PlayerEquipmentRepo playerEquipmentRepo) {
        this.playerEquipmentRepo = playerEquipmentRepo;
    }

    @Override
    public Mono<PlayerEquipment> getPlayerEquipment(String playerId) {
        return playerEquipmentRepo.findById(playerId)
                .switchIfEmpty(Mono.fromCallable(defaultPlayerEquipment(playerId)));
    }

    @Override
    public Mono<PlayerEquipment> setRightWeaponSlot(String playerId, int slot, String weaponId) {
        return null;
    }

    @Override
    public Mono<PlayerEquipment> setPropSlot(String playerId, int slot, String propClassId) {
        return null;
    }

    @Override
    public Mono<PlayerEquipment> setMagicSlot(String playerId, int slot, String magicId) {
        return null;
    }

    private static Callable<PlayerEquipment> defaultPlayerEquipment(String playerId) {
        return () -> {
            PlayerEquipment equipment = new PlayerEquipment();
            equipment.setPlayerId(playerId);
            return equipment;
        };
    }
}
