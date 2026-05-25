package icu.lyt0628.qs.repo;

import icu.lyt0628.qs.model.player.PlayerEventState;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;


public interface EventStateRepo
        extends ReactiveMongoRepository<PlayerEventState, Long> {
}
