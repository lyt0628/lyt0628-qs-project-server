package icu.lyt0628.qs.manage.service;

import icu.lyt0628.qs.model.dialog.DialogNpc;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface DialogNpcService {
    void addDialogNPC(DialogNpc npc);
    void removeDialogNPCById(String npcId);
    void updateDialogNPC(DialogNpc npc);
    Flux<DialogNpc> findAllDialogNPCs();
    Mono<DialogNpc> findDialogNPCById(String npcId);

}
