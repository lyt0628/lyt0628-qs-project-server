package top.kzre.negame.world.prefab.handler;

import lombok.extern.slf4j.Slf4j;
import top.kzre.neframework.engine.GameObject;
import top.kzre.negame.world.prefab.model.BehaviourModel;
import top.kzre.negame.world.prefab.model.BehaviourType;

import java.util.EnumMap;
import java.util.Map;

@Slf4j
public class ComponentHandlerRegistry {
    private final Map<BehaviourType, ComponentHandler> handlerMap = new EnumMap<>(BehaviourType.class);

    public void register(ComponentHandler handler) {
        BehaviourType type = handler.handledType();
        if (handlerMap.containsKey(type)) {
            log.warn("Duplicate handler for component type: {}", type);
        }
        handlerMap.put(type, handler);
    }

    public void apply(GameObject go, BehaviourModel model) {
        ComponentHandler handler = handlerMap.get(model.getType());
        if (handler == null) {
            throw new IllegalArgumentException("No handler registered for type: " + model.getType());
        }
        handler.apply(go, model);
    }
}