package icu.lyt0628.qs.manage.service;

import icu.lyt0628.qs.model.dialog.Dialog;
import icu.lyt0628.qs.model.dialog.DialogNode;
import icu.lyt0628.qs.model.dialog.DialogOption;
import icu.lyt0628.qs.repo.DialogNodeRepo;
import icu.lyt0628.qs.repo.DialogRepo;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import reactor.test.StepVerifier;

import java.util.Objects;

/**
 * 与米莉亚相撞后，重定位到明石魔学内，接下来是到达召唤魔法教室的表演
 */
@SpringBootTest
class DialogServiceImplTest {
    @Autowired
    DialogServiceImpl dialogService;
    @Autowired
    DialogRepo dialogRepo;
    @Autowired
    DialogNodeRepo dialogNodeRepo;

    @Test
    void createDialogNode() {
//        DialogNode node = new DialogNode();
//        node.setNpcId("0023");
//        node.setContent("......");

        Dialog dialog = new Dialog();
        dialog.setRid("dialog002");
//        dialog.setRootNodeId();
        StepVerifier.create(dialogRepo.save(dialog)).expectNextMatches(d->
                        Objects.equals(d.getRid(), "dialog002"))
                .verifyComplete();
    }

    @Test
    void getNodeById() {
        DialogNode node = new DialogNode();
        node.setSpeaker("谢斯塔");
        node.setContent("入学测试的时候可是倒数第一，不努力可不行。要是第一节课就迟到，会被别人说闲话的");
        StepVerifier.create(dialogService.createDialogNode("68cbf9efa9641966b8968a6f", node))
                .expectNextMatches(n-> Objects.equals(n.getContent(), node.getContent()))
                .verifyComplete();
    }

    @Test
    void createDialog() {

    }

    @Test
    void saveDialogDeep() {
    }

    @Test
    void createDialogNodeAsRoot() {
    }

    @Test
    void findDialogNodeDeep() {
    }

    @Test
    void addNodeOption() {
        DialogOption option = new DialogOption();
        option.setId("dialog-002-001");
        option.setContent("调查任务?");
        StepVerifier.create(dialogService.addNodeOption("dialog-002", option))
                .expectNextMatches(n->n.getOptions().size() == 1)
                .verifyComplete();
    }

    @Test
    void removeDialogNode() {
    }

    @Test
    void deleteDialogNodeDeep() {
    }

    @Test
    void disconnectNode() {
    }

    @Test
    void addNodeOptionGuard() {
//        DialogNode node = new DialogNode();
//        node.setNpcId("0023");
//        NPCLine line = new NPCLine();
//        line.setContent("额，这都能忘记!");
//        node.setNpcLine(line);
//
//        StepVerifier.create(dialogService.createDialogNode("dialog-002", node))
//                .expectNextMatches(n->n.getId() != null)
//                .verifyComplete();

        StepVerifier.create(dialogService.addNodeOptionGuard("68a41e0ca954511f5075976c","dialog-002-001"))
                .expectNextMatches(n->n.getOptionGuards().size() == 1)
                .verifyComplete();
    }
}