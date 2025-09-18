package icu.lyt0628.qs.manage.service;

import icu.lyt0628.qs.model.dialog.DialogNpc;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class DialogNpcServiceImplTest {

    @Autowired
    DialogNpcService dialogNPCService;

    @BeforeEach
    void setUp() {
    }

    @AfterEach
    void tearDown() {
    }

    @Test
    void addDialogNPC() {
        DialogNpc npc = new DialogNpc();
        npc.setId("000004563000"); // 资源的Id需要按一定规则统一管理
        npc.setDisplayName("神秘的声音");
        dialogNPCService.addDialogNPC(npc);
    }

    @Test
    void removeDialogNPCById() {
    }

    @Test
    void updateDialogNPC() {
    }

    @Test
    void findAllDialogNPCs() {
    }

    @Test
    void findDialogNPCById() {
    }
}