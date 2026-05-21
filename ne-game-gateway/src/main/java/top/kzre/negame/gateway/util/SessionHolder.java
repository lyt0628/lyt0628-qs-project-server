package top.kzre.negame.gateway.util;

import icu.lyt0628.qs.core.ComponentBase;
import lombok.AllArgsConstructor;
import lombok.Getter;
import top.kzre.neframework.envelope.ISession;


@Getter
@AllArgsConstructor
public class SessionHolder extends ComponentBase {
    private final ISession session;
}
