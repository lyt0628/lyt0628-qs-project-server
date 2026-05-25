package top.kzre.negame.auth.repo;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;
import top.kzre.negame.auth.model.Player;


public interface PlayerRepo extends ReactiveCrudRepository<Player, String> {
    Mono<Player> findByUsername(String username);

    Mono<Boolean> existsByUsername(String username);
}