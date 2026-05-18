package icu.lyt0628.qs.core.client;

import icu.lyt0628.qs.core.ComponentBase;
import lombok.EqualsAndHashCode;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import top.kzre.neframework.network.ChannelRequestSender;

@EqualsAndHashCode(callSuper = true)
@Value
@RequiredArgsConstructor
public class ChannelRequestSenderHolder extends ComponentBase {
    ChannelRequestSender sender;
}
