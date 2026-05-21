package icu.lyt0628.qs.core.domain.util;

import top.kzre.neframework.engine.ObjectBehaviourBase;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import top.kzre.neframework.core.Entity;


@Getter
@RequiredArgsConstructor
public class ClientHolder extends ObjectBehaviourBase {
    private final Entity client;
}
