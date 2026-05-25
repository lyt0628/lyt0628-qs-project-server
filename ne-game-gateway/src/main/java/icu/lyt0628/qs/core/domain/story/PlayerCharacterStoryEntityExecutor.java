package icu.lyt0628.qs.core.domain.story;

import org.springframework.stereotype.Component;
import top.kzre.neframework.engine.GameObject;

@Component
public class PlayerCharacterStoryEntityExecutor implements StoryEntityExecutor {

    private final GenericCharacterStoryEntityExecutor genericCharacterStoryEntityExecutor;

    public PlayerCharacterStoryEntityExecutor(GenericCharacterStoryEntityExecutor genericCharacterStoryEntityExecutor) {
        this.genericCharacterStoryEntityExecutor = genericCharacterStoryEntityExecutor;
    }

    @Override
    public void beginControl(GameObject go) {
        genericCharacterStoryEntityExecutor.beginControl(go);
    }

    @Override
    public void endControl(GameObject go) {
        genericCharacterStoryEntityExecutor.endControl(go);
    }
}
