package icu.lyt0628.qs.core.client;

import icu.lyt0628.qs.core.ComponentBase;
import icu.lyt0628.qs.core.util.messager.Messager;
import lombok.AllArgsConstructor;
import lombok.Getter;


@Getter
@AllArgsConstructor
public class MessagerHolder extends ComponentBase {
    private Messager messager;
}
