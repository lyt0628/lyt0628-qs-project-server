package icu.lyt0628.qs.manage.service;

import icu.lyt0628.qs.model.dialog.Dialog;
import icu.lyt0628.qs.model.dialog.DialogNode;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import reactor.test.StepVerifier;

/**
 * 菲利斯独白表演的结构是
 * - Dialog 组织对话
 * -- MIP 生成虚拟相机来固定机位
 * -- 实体动画，展示菲利斯的惊慌(现在没有合适的动画)
 */
@SpringBootTest
class DialogServiceTest {

    @Autowired
    private DialogService dialogService;

    @BeforeEach
    void setUp() {
    }

    @AfterEach
    void tearDown() {
    }

    @Test
    void createDialogNode() {
        var node = new DialogNode();
        node.setSpeaker("面色和善的大叔");
        node.setContent("明石学院可是培训出了许多大魔法师的学院，即便不是贵族，只要有魔法才能就能入学。");
        StepVerifier.create(dialogService.createDialogNodeAsRoot("a1c1e1_0001", node))
                .expectNextMatches(savedNode ->
                        savedNode.getSpeaker().equals("0023") &&
                                savedNode.getId().equals("dialog001"))
                .verifyComplete();
    }

    @Test
    void removeDialogNodeById() {
        var node = new DialogNode();
        node.setSpeaker("穿着制服的女学生");
        node.setContent("真是期待呢，那可是被称为黄金公主的尊贵存在, 被称为最强魔法师的天才。");
        StepVerifier.create(dialogService.createDialogNode("68b654b156a6d16e33a4dfd2", node).then())
                .verifyComplete();
    }

    @Test
    void updateDialogNode() {
        var node = new DialogNode();
        node.setSpeaker("谢斯塔");
        node.setContent("赶紧去召唤魔法教室吧");
        StepVerifier.create(dialogService.createDialogNodeAsRoot("a1c1e1_0002", node))
                .expectNext(node)
                .verifyComplete();
    }

    @Test
    void findDialogDAGByRootId() {
    }

    @Test
    void findDialogNodeById() {
    }

    @Test
    void createDialog() {
        Dialog dialog = new Dialog();
        dialog.setRid("002458");
        dialog.setRootNodeId("0025");

        DialogNode node = new DialogNode();
        node.setId("0025");
        node.setSpeaker("aaa");
        node.setContent("casvawvqwvasc");

        dialog.getDialogNodes().add(node);

        StepVerifier.create(dialogService.createDialog(dialog))
                .expectNextMatches(savedDialog ->
                        savedDialog.getRid().equals("002458") &&
                                savedDialog.getRootNodeId().equals("0025"))
                .verifyComplete();
    }

}