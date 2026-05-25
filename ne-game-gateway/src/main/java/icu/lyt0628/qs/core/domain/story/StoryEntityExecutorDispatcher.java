package icu.lyt0628.qs.core.domain.story;

import icu.lyt0628.qs.core.domain.GameEntity;
import icu.lyt0628.qs.model.constant.EntityTypes;
import org.springframework.stereotype.Component;
import top.kzre.neframework.engine.GameObject;

import java.util.HashMap;
import java.util.Map;

@Component
public class StoryEntityExecutorDispatcher implements StoryEntityExecutor, StoryEntityExecutorRegistry {
    private final Map<String, StoryEntityExecutor> executorMap = new HashMap<>();

    // 直接在构造器中注册
    public StoryEntityExecutorDispatcher(GenericCharacterStoryEntityExecutor genericCharacterStoryEntityExecutor,
                                         PlayerCharacterStoryEntityExecutor playerCharacterStoryEntityExecutor) {
        register(EntityTypes.GENERIC_CHARACTER, genericCharacterStoryEntityExecutor);
        register(EntityTypes.PLAYER_CHARACTER, playerCharacterStoryEntityExecutor);
    }

    private StoryEntityExecutor resolve(String entityType) {
        if (executorMap.containsKey(entityType)) {
            return executorMap.get(entityType);
        } else {
            throw new NoSuchEntityExecutorException(entityType);
        }
    }

    @Override
    public void beginControl(GameObject go) {
        GameEntity entity = go.requireComponent(GameEntity.class);
        String entityType = entity.getEntityType();

        StoryEntityExecutor executor = resolve(entityType);
        executor.beginControl(go);
    }

    @Override
    public void endControl(GameObject go) {
        GameEntity entity = go.requireComponent(GameEntity.class);
        String entityType = entity.getEntityType();

        StoryEntityExecutor executor = resolve(entityType);
        executor.endControl(go);
    }

    @Override
    public void register(String entityType, StoryEntityExecutor executor) {
        executorMap.put(entityType, executor);
    }
}
