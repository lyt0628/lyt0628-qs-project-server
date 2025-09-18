package icu.lyt0628.qs.service;

import icu.lyt0628.qs.model.combat.Combater;
import icu.lyt0628.qs.repo.CombaterRepo;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public class CombaterServiceImpl implements CombaterService {
    private final CombaterRepo combaterRepo;

    public CombaterServiceImpl(CombaterRepo combaterRepo) {
        this.combaterRepo = combaterRepo;
    }

    @Override
    public Mono<Combater> getCombaterByEntityRid(String entityId) {
        return combaterRepo.findById(entityId);
    }
}
