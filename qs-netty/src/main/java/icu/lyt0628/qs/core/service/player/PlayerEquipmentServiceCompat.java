package icu.lyt0628.qs.core.service.player;

import icu.lyt0628.qs.model.player.PlayerEquipment;
import reactor.core.publisher.Mono;

public interface PlayerEquipmentServiceCompat {
    Mono<PlayerEquipment> getPlayerEquipment(String playerId);

}
