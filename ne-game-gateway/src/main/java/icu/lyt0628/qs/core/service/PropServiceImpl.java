package icu.lyt0628.qs.core.service;

import icu.lyt0628.qs.model.item.NoSuchItemException;
import icu.lyt0628.qs.model.item.PropModel;
import icu.lyt0628.qs.repo.PropModelRepo;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class PropServiceImpl implements PropService {
    private final PropModelRepo propModelRepo;

    public PropServiceImpl(PropModelRepo propModelRepo) {
        this.propModelRepo = propModelRepo;
    }

    @Override
    public Mono<PropModel> getPropModel(String propId) {
        return propModelRepo.findById(propId)
                .switchIfEmpty(Mono.error(new NoSuchItemException(propId)));
    }
}
