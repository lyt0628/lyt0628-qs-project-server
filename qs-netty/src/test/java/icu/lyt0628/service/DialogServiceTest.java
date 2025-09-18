package icu.lyt0628.service;

import icu.lyt0628.qs.repo.DialogRepo;
import icu.lyt0628.qs.service.DialogService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import reactor.test.StepVerifier;

import static org.junit.jupiter.api.Assertions.assertEquals;


/**
 * 接口标准测试
 */
@SpringBootTest
class DialogServiceTest {

    @Autowired
    private DialogService dialogService;
    @Autowired
    private DialogRepo dialogRepo;

    @Test
    void getDialogByRootId() {
        StepVerifier.create(dialogRepo.findByRid("002458"))
                .assertNext(dialog -> {
                    assertEquals("002458", dialog.getRid());
                })
                .verifyComplete();
    }

    @Test
    void getDialogNode() {
        StepVerifier.create(dialogService.getDialogDeep("002458"))
                        .assertNext(dialog -> {
                            assertEquals("002458", dialog.getRid());
                        }).verifyComplete();

    }

    @Test
    void getDialogNodesRecursively() {
    }

    @Test
    void getDialogDeep() {
    }
}