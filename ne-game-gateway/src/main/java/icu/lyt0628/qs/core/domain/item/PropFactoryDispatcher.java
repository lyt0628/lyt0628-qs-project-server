package icu.lyt0628.qs.core.domain.item;

import icu.lyt0628.qs.model.item.PropImplementType;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.HashMap;

@Component
public class PropFactoryDispatcher
        implements PropFactory, PropFactoryRegistry {
    private final HashMap<PropImplementType, PropFactory> implementFactoryMap = new HashMap<>();
    private final HashMap<String, PropFactory> classFactoryMap = new HashMap<>();

    public PropFactoryDispatcher(SimpleModulePropFactory simpleModulePropFactory,
                                 HPEffectPropFactory hpEffectPropFactory) {

        registerByImplementType(PropImplementType.SIMPLE_MODULE_PROP, simpleModulePropFactory);
        registerByImplementType(PropImplementType.HP_EFFECT_PROP, hpEffectPropFactory);
    }

    @Override
    public Mono<Prop> getProp(PropFactoryContext context) {
        PropFactory factory = resolveFactory(context);

        return factory.getProp(context);
    }

    private PropFactory resolveFactory(PropFactoryContext context) {
        String propId = context.getPropId();
        PropImplementType implementType = context.getImplementType();

        if (classFactoryMap.containsKey(propId)) {
            return classFactoryMap.get(context.getPropId());
        } else {
            return implementFactoryMap.get(implementType);
        }

    }

    @Override
    public void registerByClassId(String propId, PropFactory factory) {
        classFactoryMap.put(propId, factory);
    }

    @Override
    public void registerByImplementType(PropImplementType implementType, PropFactory factory) {
        implementFactoryMap.put(implementType, factory);
    }
}
