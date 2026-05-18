package icu.lyt0628.qs.core.service.quest;

import icu.lyt0628.qs.model.quest.AcceptableQuest;
import icu.lyt0628.qs.model.quest.EventWatchQuest;
import icu.lyt0628.qs.model.quest.Quest;
import icu.lyt0628.qs.repo.QuestRepo;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class QuestQueryServiceImpl implements QuestQueryService {

    private final QuestRepo questRepo;

    public QuestQueryServiceImpl(QuestRepo questRepo) {
        this.questRepo = questRepo;
    }

    @Override
    public Mono<Quest> getQuest(String questId) {
        return questRepo.findById(questId)
                .switchIfEmpty(Mono.error(new Exception("No such quest" + questId)));
    }

    @Override
    public Flux<Quest> getAllQuests() {
        return questRepo.findAll();
    }

    @Override
    public Flux<EventWatchQuest> getAllEventWatchQuests() {
        return questRepo.findAll()
                .filter(quest -> quest instanceof EventWatchQuest)
                .cast(EventWatchQuest.class);
    }

    @Override
    public Flux<AcceptableQuest> getAllAcceptableQuests() {
        return questRepo.findAll()
                .filter(quest -> quest instanceof AcceptableQuest)
                .cast(AcceptableQuest.class);
    }

    @Override
    public Mono<AcceptableQuest> getAcceptableQuest(String questId) {
        return questRepo.findById(questId)
                .cast(AcceptableQuest.class)
                .onErrorMap(e -> new IllegalArgumentException("Quest is not an AcceptableQuest: " + questId, e));
    }


}