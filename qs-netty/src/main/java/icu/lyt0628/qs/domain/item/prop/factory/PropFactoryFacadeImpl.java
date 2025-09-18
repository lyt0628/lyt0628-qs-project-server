package icu.lyt0628.qs.domain.item.prop.factory;

import icu.lyt0628.qs.core.world.components.GameObject;
import icu.lyt0628.qs.domain.item.Prop;
import icu.lyt0628.qs.repo.PropModelRepo;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class PropFactoryFacadeImpl implements PropFactoryFacade {
    private final PropModelRepo propModelRepo;
    private final PropFactory propFactory;

    public PropFactoryFacadeImpl(PropModelRepo propModelRepo, PropFactoryDispatcher propFactory) {
        this.propModelRepo = propModelRepo;
        this.propFactory = propFactory;
    }

    @Override
    public Mono<Prop> getProp(String propId, GameObject gameObject) {
        return propModelRepo.findById(propId)
                .flatMap(model->{
                    PropFactoryContextImpl propFactoryContext = new PropFactoryContextImpl(
                            gameObject, propId, model.getImplementType()
                    );
                    return propFactory.getProp(propFactoryContext);
                });


    }
}
