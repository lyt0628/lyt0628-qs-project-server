package icu.lyt0628.qs.repo;


import icu.lyt0628.qs.model.story.StoryPoint;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

public interface StoryPointRepo
        extends ReactiveMongoRepository<StoryPoint, String> {

}
