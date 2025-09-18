package icu.lyt0628.qs.manage.service;

import icu.lyt0628.qs.model.player.PlayerInventory;
import icu.lyt0628.qs.repo.PlayerInventoryRepo;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.Map;

@Service
public class PlayerInventoryServiceImpl implements PlayerInventoryService{
    private final PlayerInventoryRepo playerInventoryRepo;

    public PlayerInventoryServiceImpl(PlayerInventoryRepo playerInventoryRepo) {
        this.playerInventoryRepo = playerInventoryRepo;
    }

    @Override
    public Mono<PlayerInventory> getPlayerInventory(String playerId) {
        return playerInventoryRepo.findById(playerId);
    }

    @Override
    public Mono<PlayerInventory> addWeapon(String playerId, String weaponId) {
        return playerInventoryRepo.findById(playerId)
                .flatMap(playerInventory -> {
                    playerInventory.getWeapons().add(weaponId);
                    return playerInventoryRepo.save(playerInventory);
                });
    }

    @Override
    public Mono<PlayerInventory> addProp(String playerId, String propId, int count) {
        if(count < 0){
            throw new IllegalArgumentException();
        }
        return playerInventoryRepo.findById(playerId)
                .flatMap(playerInventory -> {
                    Map<String, Integer> props = playerInventory.getProps();
                    Integer old;
                    old = props.getOrDefault(propId, 0);
                    props.put(propId, old + count);

                    return playerInventoryRepo.save(playerInventory);
                });
    }


}
