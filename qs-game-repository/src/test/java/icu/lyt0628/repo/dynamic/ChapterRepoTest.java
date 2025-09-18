//package icu.lyt0628.repo.dynamic;
//
//import icu.lyt0628.qs.model.story.Chapter;
//import icu.lyt0628.qs.repo.ChapterRepo;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.autoconfigure.data.mongo.DataMongoTest;
//import reactor.test.StepVerifier;
//
//import java.util.ArrayList;
//import java.util.List;
//
//import static org.junit.jupiter.api.Assertions.assertEquals;
//
//
//@DataMongoTest
//class ChapterRepoTest {
//    @Autowired
//    ChapterRepo chapterRepo;
//
//    @Test
//    void should_save_and_retrieve_chapter() {
//        // Given
//        Chapter chapter = new Chapter();
////        ,
//        chapter.setId("test-id");
//        List<String> rootIds = new ArrayList<>();
//        rootIds.add("event-456");
////        chapter.setEventGraphs(rootIds);
//
//        // When
//        StepVerifier.create(chapterRepo.save(chapter))
//                // Then
//                .assertNext(saved -> {
//                    assertEquals("test-id", saved.getId());
//                    assertEquals(rootIds, saved.getEventGraphs());
//                })
//                .verifyComplete();
//
//        StepVerifier.create(chapterRepo.findById("test-id"))
//                .assertNext(found -> {
//                    assertEquals("event-456", found.getEventGraphs());
//                })
//                .verifyComplete();
//    }
//}