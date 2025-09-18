package icu.lyt0628.qs.manage.service;

import icu.lyt0628.qs.model.story.StoryPointType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import reactor.test.StepVerifier;

/**
 * 如何维护住intertacbleNpc 的动画. 比如说让这个 interactableNpc 交流，
 * 合适的做法是，像 genericcharacter 一样，做一个上层的 controller。内部维护一个状态机
 */
@SpringBootTest
class EventServiceImplTest {

    @Autowired
    private EventServiceImpl eventService;

//    @Test
//    void createEvent() {
//        Event e = new Event();
//        e.setRootPointId("1");
//        StepVerifier.create(eventService.createEvent(e))
//                .expectNextMatches(event ->e.getId() != null
//                && Objects.equals(e.getRootPointId(), "1"))
//                .verifyComplete();
//    }

    @Test
    void createStoryPoint(){
//        var prevId = "perf-001";
//        PerformanceStoryPoint sp = new PerformanceStoryPoint();
//        sp.setPerfId("vfx-001");
//        sp.setId("sp00002");
//        sp.setType(StoryPointType.PERFORMANCE);
//        StepVerifier.create(eventService.createStoryPoint(prevId, sp))
//                .expectNextMatches(p->
//                        Objects.equals(p.getId(), "sp00002")
//                && p.getType() == StoryPointType.PERFORMANCE)
//                .verifyComplete();

//        PerformanceStoryPoint storyPoint = new PerformanceStoryPoint();
//        storyPoint.setId("tl-001");
//        storyPoint.setType(StoryPointType.PERFORMANCE);
//        storyPoint.setPerfId("tl-a1c1e1_Ruby_Daemon_divatation");
//        StepVerifier.create(eventService.createStoryPoint("vfx-001", storyPoint))
//                .expectNext()
//                .verifyComplete();

        // 文本表演，菲利斯到达召唤魔法教室就座后，黄金公主米莉亚闪亮登场
        StepVerifier.create(eventService.createStoryPoint("68ca37b570e6fc0a361e513c", StoryPointType.PERFORMANCE))
                .verifyComplete();
    }

    @Test
    void getById() {
        StepVerifier.create(eventService.createStoryPointAsRoot("68c27006bb707332d08b9221", StoryPointType.PERFORMANCE))
                .verifyComplete();
    }

    @Test
    void addSpawnEntity() {
        StepVerifier.create(eventService.createStoryPointAsRoot("68c39f775cc5a105a108a134", StoryPointType.UNTIL_POSITION))
                .verifyComplete();
    }

    @Test
    void addSpawnEntities() {
        StepVerifier.create(eventService.createStoryPoint("68c97a4f5fa853545b8708e5", StoryPointType.UNTIL_POSITION))
                .verifyComplete();
    }

    @Test
    void removeSpawnEntity() {
        StepVerifier.create(eventService.createStoryPointBetween("68ca36d8ba2c5d4c7a9583f7", "68ca37b570e6fc0a361e513c", StoryPointType.PERFORMANCE))
                .verifyComplete();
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
    }

    @Test
    void createStoryPointAsRoot() {
//        StepVerifier.create(eventService.createStoryPointAsRoot("689eee201857e1245b5d1807", StoryPointType.PERFORMANCE))
//                .expectNextMatches(s->
//                        s.getId() != null
//                && s.getType() == StoryPointType.PERFORMANCE)
//                .verifyComplete();
    }

    @Test
    void removeStoryPoint() {
    }
}