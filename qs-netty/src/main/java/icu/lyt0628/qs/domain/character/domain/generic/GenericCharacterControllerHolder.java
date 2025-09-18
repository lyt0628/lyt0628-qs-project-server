package icu.lyt0628.qs.domain.character.domain.generic;

import icu.lyt0628.qs.core.world.components.ObjectBehaviourBase;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class GenericCharacterControllerHolder extends ObjectBehaviourBase {
    private final GenericCharacterController controller;
}
