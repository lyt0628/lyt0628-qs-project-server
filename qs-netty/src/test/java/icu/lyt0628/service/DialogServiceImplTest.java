package icu.lyt0628.service;

import icu.lyt0628.qs.service.DialogServiceImpl;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import reactor.test.StepVerifier;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
class DialogServiceImplTest {

    @Autowired
    DialogServiceImpl dialogService;

    @Test
    void getDialogNodesRecursively() {
        StepVerifier.create(dialogService.getDialogNodesRecursively("dialog001"))
                .assertNext(node->{
                    assertEquals("dialog001", node.getId());
                    assertEquals(1, node.getAdjacentNodeIds().size());
                })
                .assertNext(node->{
                    assertEquals("dialog-002", node.getId());
                })
                .verifyComplete();
    }
}