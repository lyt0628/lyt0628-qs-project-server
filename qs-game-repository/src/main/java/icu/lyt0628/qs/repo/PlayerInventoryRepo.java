package icu.lyt0628.qs.repo;

import icu.lyt0628.qs.model.player.PlayerInventory;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

public interface PlayerInventoryRepo extends ReactiveMongoRepository<PlayerInventory, String > {
}
