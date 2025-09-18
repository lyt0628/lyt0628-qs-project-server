package icu.lyt0628.qs.service;

import icu.lyt0628.qs.model.dialog.DialogNpc;
import icu.lyt0628.qs.repo.DialogNpcRepo;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class DialogNPCServiceImpl implements DialogNPCService{
    private final DialogNpcRepo npcRepo;

    public DialogNPCServiceImpl(DialogNpcRepo npcRepo) {
        this.npcRepo = npcRepo;
    }

    @Override
    public Mono<DialogNpc> getDialogNPC(String npcId) {
        return npcRepo.findById(npcId);
    }

    @Override
    public Flux<DialogNpc> getDialogNPCs(Flux<String> npcIds) {
        return npcRepo.findAllById(npcIds);
    }
}
