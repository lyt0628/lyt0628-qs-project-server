package icu.lyt0628.qs.domain.story;

import icu.lyt0628.qs.core.world.components.GameObject;
import org.springframework.stereotype.Component;

@Component
public class PlayerCharacterStoryEntityExecutor implements StoryEntityExecutor{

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
