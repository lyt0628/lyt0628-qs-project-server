package icu.lyt0628.qs.manage.service;

import icu.lyt0628.qs.model.story.Act;
import icu.lyt0628.qs.model.story.GameStory;
import icu.lyt0628.qs.model.story.NoSuchActException;
import icu.lyt0628.qs.repo.ActRepo;
import icu.lyt0628.qs.repo.GameStoryRepo;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

import static icu.lyt0628.qs.model.constant.Constants.MAIN_STORY_ID;

@Service
public class GameStoryServiceImpl implements GameStoryService {


    private final GameStoryRepo storyRepo;
    private final ActRepo actRepo;


    public GameStoryServiceImpl(GameStoryRepo storyRepo, ActRepo actRepo) {
        this.storyRepo = storyRepo;
        this.actRepo = actRepo;
    }

    @Override
    public Mono<GameStory> getMainStory() {
        return storyRepo.findById(MAIN_STORY_ID)
                .switchIfEmpty(Mono.defer(()->{
                    GameStory gameStory = new GameStory();
                    gameStory.setId(MAIN_STORY_ID);
                    return storyRepo.save(gameStory);
                }));
    }

    @Override
    public Mono<Act> createMainStoryAct() {
        Act act = new Act();
        return actRepo.save(act)
                .flatMap(act1 -> getMainStory()
                        .flatMap(story -> {
                    story.addAct(act);
                    return storyRepo.save(story);
                }).then(Mono.just(act1)));
    }

    @Override
    public Flux<Act> getMainStoryActs() {
        return getMainStory()
                .flatMapMany(story-> Flux.fromIterable(story.getActIds())
                        .flatMap(actId-> actRepo.findById(actId)
                                .switchIfEmpty(Mono.error(new NoSuchActException(actId)))));
    }


}
