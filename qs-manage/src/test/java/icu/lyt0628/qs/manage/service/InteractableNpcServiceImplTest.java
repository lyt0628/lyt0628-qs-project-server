package icu.lyt0628.qs.manage.service;

import icu.lyt0628.qs.model.interact.DialogInteraction;
import icu.lyt0628.qs.model.interact.InteractionType;
import icu.lyt0628.qs.model.interact.InteractableNpc;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import reactor.test.StepVerifier;

import java.util.Objects;
import java.util.UUID;

@SpringBootTest
class InteractableNpcServiceImplTest {

    @Autowired
    private InteractableNpcServiceImpl interactableNpcService;
    @Test
    void createInteractableNpc() {
        var npc = new InteractableNpc();
        npc.setEntityRid("68cb68dc7dd13b672b2f87f3"); // 谢斯塔
        var i = new DialogInteraction();
        i.setDialogId("dialog002");
        i.setPersist(false);
        i.setRepeat(true);
        i.setRepeatLimit(0);
        npc.getInteractions().add(i);
        StepVerifier.create(interactableNpcService.createInteractableNpc(npc))
                .expectNext(npc)
                .verifyComplete();
    }
}