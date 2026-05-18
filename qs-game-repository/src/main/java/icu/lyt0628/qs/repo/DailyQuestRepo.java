package icu.lyt0628.qs.repo;

import icu.lyt0628.qs.model.quest.DailyQuest;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

public interface DailyQuestRepo extends ReactiveMongoRepository<DailyQuest, String> {
}
