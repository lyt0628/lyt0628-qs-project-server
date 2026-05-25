package icu.lyt0628.qs.core.domain.item;

import icu.lyt0628.qs.model.item.HPEffectPropModel;
import icu.lyt0628.qs.repo.PropModelRepo;
import org.apache.commons.lang3.NotImplementedException;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import top.kzre.neframework.engine.GameObject;

@Component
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
                .flatMap(model -> {

                    // 根据实现类型设置详细的数据
                    PropModel m;
                    switch (model.getImplementType()) {
                        case HP_EFFECT_PROP -> {
                            HPEffectPropModel hpEffectPropModel = (HPEffectPropModel) model;
                            m = new HpEffectPropModel(model.getClassId(), model.isDepletable(), model.getCooldown(), hpEffectPropModel.getRadio(), hpEffectPropModel.getDelta());
                        }
                        case SIMPLE_MODULE_PROP ->
                                m = new SimpleModulePropModel(model.getClassId(), model.isDepletable(), model.getCooldown());
                        case null, default -> {
                            throw new NotImplementedException();
                        }
                    }

                    PropFactoryContextAdapter propFactoryContext = new PropFactoryContextAdapter(
                            gameObject, propId, model.getImplementType(), model.getModule(), m
                    );

                    return propFactory.getProp(propFactoryContext);
                });
    }
}
