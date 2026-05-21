package icu.lyt0628.qs.core.service.player;

import icu.lyt0628.qs.model.player.PlayerEquipment;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import top.kzre.neframework.core.Entity;

@Service
public class PlayerEquipmentServiceImpl implements PlayerEquipmentService {

    @Override
    public Mono<PlayerEquipment> getPlayerEquipment(String playerId) {
        return Mono.empty();
    }



    @Override
    public Mono<Void> equipWeapon(Entity client, int slot, String weaponId) {
        return Mono.empty();
    }

    @Override
    public Mono<Void> switchWeapon(Entity client) {
        return Mono.empty();
    }

    @Override
    public Mono<Void> unequipWeapon(Entity client) {
        return Mono.empty();
    }

    @Override
    public Mono<Void> setWeaponSlot(Entity client, int slot, String weaponId) {
        return Mono.empty();
    }

    @Override
    public Mono<Void> useProp(Entity client, int slot) {
        return Mono.empty();
    }

    @Override
    public Mono<Void> setPropSlot(Entity client, int slot, String propId) {
        return Mono.empty();
    }
}