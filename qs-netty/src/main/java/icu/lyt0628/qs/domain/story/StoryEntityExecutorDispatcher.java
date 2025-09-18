package icu.lyt0628.qs.domain.story;

import icu.lyt0628.qs.core.world.components.GameObject;
import icu.lyt0628.qs.domain.GameEntity;
import icu.lyt0628.qs.model.entity.EntityTypes;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class StoryEntityExecutorDispatcher implements StoryEntityExecutor, StoryEntityExecutorRegistry{
    private final Map<String, StoryEntityExecutor> executorMap = new HashMap<>();

    // 直接在构造器中注册
    public StoryEntityExecutorDispatcher(GenericCharacterStoryEntityExecutor genericCharacterStoryEntityExecutor,
                                         PlayerCharacterStoryEntityExecutor playerCharacterStoryEntityExecutor){
        register(icu.lyt0628.qs.constant.EntityTypes.GENERIC_CHARACTER, genericCharacterStoryEntityExecutor);
        register(icu.lyt0628.qs.constant.EntityTypes.PLAYER_CHARACTER, playerCharacterStoryEntityExecutor);
    }

    private StoryEntityExecutor resolve(String entityType){
        if(executorMap.containsKey(entityType)){
            return executorMap.get(entityType);
        }else {
            throw new NoSuchEntityExecutorException(entityType);
        }
    }

    @Override
    public void beginControl(GameObject go) {
        GameEntity entity = go.getComponent(GameEntity.class);
        String entityType = entity.getEntityType();

        StoryEntityExecutor executor = resolve(entityType);
        executor.beginControl(go);
    }

    @Override
    public void endControl(GameObject go) {
        GameEntity entity = go.getComponent(GameEntity.class);
        String entityType = entity.getEntityType();

        StoryEntityExecutor executor = resolve(entityType);
        executor.endControl(go);
    }

    @Override
    public void register(String entityType, StoryEntityExecutor executor) {
        executorMap.put(entityType, executor);
    }
}
