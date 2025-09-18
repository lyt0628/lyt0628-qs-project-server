package icu.lyt0628.qs.manage.service;

import icu.lyt0628.qs.model.story.StoryPointType;
import icu.lyt0628.qs.model.story.UntilDefeatStoryPoint;
import icu.lyt0628.qs.repo.StoryPointRepo;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import reactor.test.StepVerifier;

import java.util.Objects;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class StoryPointServiceImplTest {

    @Autowired
    private StoryPointServiceImpl storyPointService;
    @Autowired
    private StoryPointRepo storyPointRepo;

    /**
     *
     */
    @Test
    void changeStoryPointType() {
        StepVerifier.create(storyPointService.setPerformance("68c2eed90ca36354022c4a6a", ""))
                .expectNext()
                .verifyComplete();
        // 如果我希望在，Timeline 表演完的对话节点保持虚拟相机怎么办，答案是创建一份新的虚拟相机，位置和原本虚拟相机的结束位置相同并设置好绑定

    }

    @Test
    void getById() {
    }

    @Test
    void addSpawnEntity() {
    }

    @Test
    void addSpawnEntities() {
    }

    @Test
    void removeSpawnEntity() {
    }

    @Test
    void addDespawnEntity() {
    }

    @Test
    void removeDespawnEntity() {
    }

    @Test
    void addDirtyEntity() {
    }

    @Test
    void removeDirtyEntity() {
        UntilDefeatStoryPoint storyPoint = new UntilDefeatStoryPoint();
        storyPoint.getTargetIds().add("agent");

        StepVerifier.create(storyPointRepo.save(storyPoint))
                .expectNextMatches(sp->sp.getTargetIds().size() == 1)
                .verifyComplete();
    }

    @Test
    void setPerformance() {
        StepVerifier.create(storyPointService.setPerformance( "689eeef07c30b06480767aa7", "perf-001"))
                .expectNextMatches(s->
                        Objects.equals(s.getId(), "689eeef07c30b06480767aa7")
                && s.getType() == StoryPointType.PERFORMANCE
                && Objects.equals(s.getPerfId(), "perf-001"))
                .verifyComplete();

    }
}