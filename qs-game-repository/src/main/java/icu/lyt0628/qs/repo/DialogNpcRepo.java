package icu.lyt0628.qs.repo;

import icu.lyt0628.qs.model.dialog.DialogNpc;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

public interface DialogNpcRepo
        extends ReactiveMongoRepository<DialogNpc,String> {
}
