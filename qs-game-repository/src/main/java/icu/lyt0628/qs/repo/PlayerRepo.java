package icu.lyt0628.qs.repo;

import icu.lyt0628.qs.model.player.Player;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

public interface PlayerRepo extends ReactiveCrudRepository<Player, String> {

}
