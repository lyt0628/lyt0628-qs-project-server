package icu.lyt0628.qs.core.service.player.story;

import icu.lyt0628.qs.core.EntityExtendedState;
import icu.lyt0628.qs.core.misc.ClientEntityExtendedStateKeys;
import top.kzre.neframework.core.Entity;

import java.time.Instant;

public class StoryUtils {
    public static void updateTimestamp(Entity client) {
        EntityExtendedState extendedState = client.requireComponent(EntityExtendedState.class);
        extendedState.put(ClientEntityExtendedStateKeys.CLIENT_EXTENDED_STATE_KEY_STORY_SYSTEM_UPDATE_TIME,
                Instant.now().toEpochMilli());
    }
}
