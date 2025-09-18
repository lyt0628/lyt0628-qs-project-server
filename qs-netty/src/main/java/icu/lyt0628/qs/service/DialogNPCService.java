package icu.lyt0628.qs.service;

import icu.lyt0628.qs.model.dialog.DialogNpc;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface DialogNPCService {
    Mono<DialogNpc> getDialogNPC(String npcId);
    Flux<DialogNpc> getDialogNPCs(Flux<String> npcIds);
}
