package icu.lyt0628.qs.service;

import icu.lyt0628.qs.model.item.ItemModel;
import icu.lyt0628.qs.model.item.ItemType;
import icu.lyt0628.qs.repo.PlayerInventoryRepo;
import icu.lyt0628.qs.repo.PropModelRepo;
import icu.lyt0628.qs.repo.WeaponInstanceRepo;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.Map;

@Service
public class PlayerInventoryServiceImpl implements PlayerInventoryService{
    private final PlayerInventoryRepo playerInventoryRepo;
    private final WeaponInstanceRepo weaponInstanceRepo;
    private final PropModelRepo propModelRepo;


    public PlayerInventoryServiceImpl(PlayerInventoryRepo playerInventoryRepo, WeaponInstanceRepo weaponInstanceRepo, PropModelRepo propModelRepo) {
        this.playerInventoryRepo = playerInventoryRepo;
        this.weaponInstanceRepo = weaponInstanceRepo;
        this.propModelRepo = propModelRepo;
    }

    // 没有那种方便的单个方法，武器，道具什么的得分开拿才行


    @Override
    public boolean hasItem(String playerId, String itemId) {
        return false;
    }

    @Override
    public void addItem(String playerId, ItemModel item) {

    }

    @Override
    public Mono<Void> addItem(String playerId, String itemId, ItemType itemType) {
        return switch (itemType) {
            case PROP ->  // 道具只要添加仓库中对该道具的计数就好
                    playerInventoryRepo.findById(playerId)
                            .flatMap(playerInventory -> {
                                Map<String, Integer> props = playerInventory.getProps();
                                props.put(itemId, props.getOrDefault(itemId, 0) + 1);

                                playerInventory.setProps(props);
                                return playerInventoryRepo.save(playerInventory);
                            }).then();
            case WEAPON ->  // 武器的话就必须克隆一份实例了,因为武器有实例级别的数据
                    weaponInstanceRepo.findById(itemId)
                            .flatMap(weaponInstance -> {
                                weaponInstance.setId(null);// id 设为空，会重新创建一份记录
                                return weaponInstanceRepo.save(weaponInstance);
                            }).flatMap(weaponInstance -> playerInventoryRepo.findById(playerId)
                                    .flatMap(playerInventory -> {
                                        playerInventory.getWeapons().add(weaponInstance.getId());

                                        return playerInventoryRepo.save(playerInventory);
                                    })).then();
            case null, default -> Mono.empty();
        };

    }

    @Override
    public void removeItem(String playerId, String itemId) {

    }

    @Override
    public boolean hasItemClass(String playerId, String classId) {
        return false;
    }

    @Override
    public boolean hasProp(String playerId, String propClassId) {
        return false;
    }

    @Override
    public Mono<Void> decreaseProp(String playerId, String propClassId) {
        return null;
    }
}
