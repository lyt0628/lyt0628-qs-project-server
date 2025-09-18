package icu.lyt0628.qs.domain.item.prop.factory;

import icu.lyt0628.qs.core.world.components.GameObject;
import icu.lyt0628.qs.domain.character.view.support.BehaviourModuleProvider;
import icu.lyt0628.qs.domain.character.view.support.BehaviourModuleSpec;
import icu.lyt0628.qs.domain.item.Prop;
import icu.lyt0628.qs.domain.item.prop.PropModel;
import icu.lyt0628.qs.domain.item.prop.SimpleModuleProp;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public class SimpleModulePropFactory implements PropFactory{
    @Override
    public Mono<Prop> getProp(PropFactoryContext context) {
        return Mono.defer(()->{
            GameObject go = context.getGameObject();
            String propId = context.getPropId();
            BehaviourModuleProvider moduleProvider = go.getComponent(BehaviourModuleProvider.class);
            BehaviourModuleSpec module = moduleProvider.require(formatModuleId(propId));

            PropModel model = new PropModel("", propId, true);

            return Mono.just(new SimpleModuleProp(model, module));
        });
    }

    private static String formatModuleId(String propId) {
        return "lmp_" + propId;
    }


}
