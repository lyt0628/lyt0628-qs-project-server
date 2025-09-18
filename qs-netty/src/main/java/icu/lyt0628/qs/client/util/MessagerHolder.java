package icu.lyt0628.qs.client.util;

import icu.lyt0628.qs.common.ecs.ComponentBase;
import icu.lyt0628.qs.util.messager.Messager;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class MessagerHolder extends ComponentBase {
    private Messager messager;
}
