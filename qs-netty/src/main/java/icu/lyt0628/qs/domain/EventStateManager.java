package icu.lyt0628.qs.domain;

import icu.lyt0628.qs.common.ecs.ComponentBase;
import icu.lyt0628.qs.domain.story.PlayerEventState;

import java.util.HashMap;

public class EventStateManager extends ComponentBase {
    private final HashMap<String, PlayerEventState> eventStateMap = new HashMap<>();

}