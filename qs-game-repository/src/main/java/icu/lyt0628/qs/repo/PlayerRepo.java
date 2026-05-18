package icu.lyt0628.qs.repo;

import icu.lyt0628.qs.model.player.Player;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

public interface PlayerRepo extends ReactiveCrudRepository<Player, String> {
    Mono<Player> findByUsername(String username);
}
