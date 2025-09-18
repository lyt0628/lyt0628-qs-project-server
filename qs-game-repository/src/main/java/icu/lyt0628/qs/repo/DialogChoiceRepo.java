package icu.lyt0628.qs.repo;

import icu.lyt0628.qs.model.player.DialogChoice;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;


public interface DialogChoiceRepo
    extends ReactiveCrudRepository<DialogChoice, Long> {
}
