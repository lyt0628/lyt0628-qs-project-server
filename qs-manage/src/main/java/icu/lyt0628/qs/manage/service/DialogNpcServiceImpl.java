package icu.lyt0628.qs.manage.service;

import icu.lyt0628.qs.model.dialog.DialogNpc;
import icu.lyt0628.qs.repo.DialogNpcRepo;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class DialogNpcServiceImpl implements DialogNpcService {
    private final DialogNpcRepo npcRepo;

    public DialogNpcServiceImpl(DialogNpcRepo npcRepo) {
        this.npcRepo = npcRepo;
    }

    @Override
    public void addDialogNPC(DialogNpc npc) {
        npcRepo.save(npc).subscribe();
    }

    @Override
    public void removeDialogNPCById(String npcId) {
        npcRepo.deleteById(npcId).subscribe();
    }

    @Override
    public void updateDialogNPC(DialogNpc npc) {
        npcRepo.save(npc).subscribe();
    }

    @Override
    public Flux<DialogNpc> findAllDialogNPCs() {
        return npcRepo.findAll();
    }

    @Override
    public Mono<DialogNpc> findDialogNPCById(String npcId) {
        return npcRepo.findById(npcId);
    }
}
