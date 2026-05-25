package icu.lyt0628.qs.core.service.player;

import icu.lyt0628.qs.model.player.PlayerEquipment;
import icu.lyt0628.qs.repo.PlayerEquipmentRepo;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class PlayerEquipmentServiceCompatImpl implements PlayerEquipmentServiceCompat {
    // 我们约定
    //武器最大槽位有四个，道具最大槽位有八个
    private static final int MAX_WEAPON_SLOT = 4;
    private static final int MAX_PROP_SLOT = 8;


    private final PlayerEquipmentRepo playerEquipmentRepo;

    public PlayerEquipmentServiceCompatImpl(PlayerEquipmentRepo playerEquipmentRepo) {
        this.playerEquipmentRepo = playerEquipmentRepo;
    }

    private static PlayerEquipment defaultPlayerEquipment(String playerId) {
        PlayerEquipment equipment = new PlayerEquipment();
        equipment.setPlayerId(playerId);
        return equipment;
    }

    @Override
    public Mono<PlayerEquipment> getPlayerEquipment(String playerId) {
        // TODO 获取时候进行数据修正，如果玩家没有持有则删除引用

        return playerEquipmentRepo.findByPlayerId(playerId)
                .switchIfEmpty(Mono.just(defaultPlayerEquipment(playerId)));
    }
}
