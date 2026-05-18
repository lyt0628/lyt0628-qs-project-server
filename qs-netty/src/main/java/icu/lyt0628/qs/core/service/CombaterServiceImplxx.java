package icu.lyt0628.qs.core.service;

import icu.lyt0628.qs.model.combat.Combater;
import icu.lyt0628.qs.repo.CombaterRepo;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Deprecated
@Component
public class CombaterServiceImplxx implements CombaterService {
    private final CombaterRepo combaterRepo;

    public CombaterServiceImplxx(CombaterRepo combaterRepo) {
        this.combaterRepo = combaterRepo;
    }

    @Override
    public Mono<Combater> getCombaterByEntityRid(String entityId) {
        return combaterRepo.findById(entityId);
    }
}
