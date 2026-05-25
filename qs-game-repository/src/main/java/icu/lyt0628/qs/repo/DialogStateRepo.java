package icu.lyt0628.qs.repo;

import icu.lyt0628.qs.model.player.DialogState;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;


public interface DialogStateRepo
        extends ReactiveCrudRepository<DialogState, Long> {
}
