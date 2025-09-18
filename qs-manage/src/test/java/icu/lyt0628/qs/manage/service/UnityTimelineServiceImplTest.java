//package icu.lyt0628.qs.manage.service;
//
//import icu.lyt0628.qs.model.unity_timeline.Timeline;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.context.SpringBootTest;
//import reactor.test.StepVerifier;
//
//import java.util.Objects;
//
//@SpringBootTest
//class UnityTimelineServiceImplTest {
//    @Autowired
//    UnityTimelineServiceImpl timelineService;
//
//    @Test
//    void saveTimeline() {
//        var timeline = new Timeline();
//        timeline.setId("a1c1e1_Ruby_Daemon_divatation");
//        timeline.setAsset("tl_a1c1e1_Ruby_Daemon_divatation");
//        // 涉及实体绑定，涉及到程序核心了
//
//        StepVerifier.create(timelineService.saveTimeline(timeline))
//                .expectNextMatches(t->
//                        Objects.equals(t.getId(), timeline.getId()))
//                .verifyComplete();
//    }
//}