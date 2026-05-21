package top.kzre.negame.gateway.util;

import icu.lyt0628.qs.core.ComponentBase;
import lombok.AllArgsConstructor;
import lombok.Getter;
import top.kzre.neframework.envelope.RegisteredRequestSender;

@Getter
@AllArgsConstructor
public class RequestSenderHolder extends ComponentBase {
    private final RegisteredRequestSender sender;
}
