package icu.lyt0628.qs.repo;

import icu.lyt0628.qs.model.dialog.DialogNode;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

public interface DialogNodeRepo
        extends ReactiveMongoRepository<DialogNode,String> {

}
