package icu.lyt0628.qs.repo;

import icu.lyt0628.qs.model.story.Act;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Flux;

public interface ActRepo extends ReactiveMongoRepository<Act, String> {

}
