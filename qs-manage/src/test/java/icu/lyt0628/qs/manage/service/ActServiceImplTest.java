package icu.lyt0628.qs.manage.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import reactor.test.StepVerifier;

@SpringBootTest
class ActServiceImplTest {

    @Autowired
    private ActServiceImpl actService;

    @Test
    void createActChapter() {
        StepVerifier.create(actService.createChapterGraph("68c26fad2de0a96ebd6b190f"))
                .verifyComplete();
    }

    @Test
    void addSpawnEntity() {
        StepVerifier.create(actService.addSpawnEntity("689eba9bf65b5f126d579643",
                        "d21f9796-6e97-4588-a6a0-1af6a8bec123"))
                .expectNextMatches(c->c.getId() != null)
                .verifyComplete();
    }
}