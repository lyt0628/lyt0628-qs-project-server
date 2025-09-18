package icu.lyt0628.qs.manage.service;

import icu.lyt0628.qs.model.combat.Combater;
import icu.lyt0628.qs.repo.CombaterRepo;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class CombaterServiceImpl implements CombaterService{
    private final CombaterRepo combaterRepo;

    public CombaterServiceImpl(CombaterRepo combaterRepo) {
        this.combaterRepo = combaterRepo;
    }

    @Override
    public Mono<Combater> saveCombater(Combater combater) {
        return combaterRepo.save(combater);
    }
}
