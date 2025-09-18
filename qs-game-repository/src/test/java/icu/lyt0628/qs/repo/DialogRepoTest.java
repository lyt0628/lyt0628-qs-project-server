package icu.lyt0628.qs.repo;

import icu.lyt0628.qs.model.dialog.Dialog;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import reactor.test.StepVerifier;

import static org.junit.jupiter.api.Assertions.*;
@SpringBootTest
class DialogRepoTest {
    @Autowired
    DialogRepo dialogRepo;

    @Test
    void te(){
        var dialog = new Dialog();
        dialog.setRid("dialog-123");
        dialog.setRootNodeId("234");
        StepVerifier.create(dialogRepo.save(dialog))
                .assertNext(d->{
                    assertEquals("dialog-123",dialog.getRid());
                    assertEquals("234", dialog.getRootNodeId());
                })
                .verifyComplete();
    }
}