package icu.lyt0628.qs.core.domain;

import icu.lyt0628.qs.core.ComponentBase;
import icu.lyt0628.qs.core.domain.story.PlayerEventState;

import java.util.HashMap;

public class EventStateManager extends ComponentBase {
    private final HashMap<String, PlayerEventState> eventStateMap = new HashMap<>();

}