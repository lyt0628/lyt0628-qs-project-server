package icu.lyt0628.qs.repo;

import icu.lyt0628.qs.model.quest.Quest;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

public interface QuestRepo extends ReactiveMongoRepository<Quest, String> {
}
