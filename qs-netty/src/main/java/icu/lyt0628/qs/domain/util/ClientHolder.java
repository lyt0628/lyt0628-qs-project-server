package icu.lyt0628.qs.domain.util;

import icu.lyt0628.qs.common.ecs.Entity;
import icu.lyt0628.qs.core.world.components.ObjectBehaviourBase;
import lombok.Getter;
import lombok.RequiredArgsConstructor;


@Getter
@RequiredArgsConstructor
public class ClientHolder extends ObjectBehaviourBase {

    private final Entity client;

}
