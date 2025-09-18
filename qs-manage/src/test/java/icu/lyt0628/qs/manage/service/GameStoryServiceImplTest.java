package icu.lyt0628.qs.manage.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import reactor.test.StepVerifier;

import java.util.Objects;

import static icu.lyt0628.qs.model.constant.Constants.MAIN_STORY_ID;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class GameStoryServiceImplTest {

    @Autowired
    private GameStoryServiceImpl storyService;

    @Test
    void getMainStory() {
        StepVerifier.create(storyService.getMainStory())
                .expectNextMatches(story->
                        Objects.equals(story.getId(), MAIN_STORY_ID))
                .verifyComplete();
    }

    @Test
    void createMainStoryAct() {
        StepVerifier.create(storyService.createMainStoryAct())
                .expectNextMatches(act -> act.getId() != null)
                .verifyComplete();
    }
}