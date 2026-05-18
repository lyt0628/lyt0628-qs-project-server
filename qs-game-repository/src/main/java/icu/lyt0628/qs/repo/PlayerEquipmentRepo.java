package icu.lyt0628.qs.repo;

import icu.lyt0628.qs.model.player.PlayerEquipment;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Mono;

public interface PlayerEquipmentRepo extends ReactiveMongoRepository<PlayerEquipment, String> {
    Mono<PlayerEquipment> findByPlayerId(String playerId);
}
