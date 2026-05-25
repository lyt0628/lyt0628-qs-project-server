package icu.lyt0628.qs.core.domain.item;

import icu.lyt0628.qs.core.domain.character.support.BehaviourModuleProvider;
import icu.lyt0628.qs.core.domain.character.support.BehaviourModuleSpec;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import top.kzre.neframework.engine.GameObject;

@Component
public class SimpleModulePropFactory implements PropFactory {
    @Override
    public Mono<Prop> getProp(PropFactoryContext context) {
        return Mono.defer(() -> {
            GameObject go = context.getGameObject();
            BehaviourModuleProvider moduleProvider = go.requireComponent(BehaviourModuleProvider.class);
            BehaviourModuleSpec module = moduleProvider.getBehaviourModule(context.getModule());

            PropModel model = context.getModel();

            return Mono.just(new SimpleModuleProp(model, module));
        });
    }


}
