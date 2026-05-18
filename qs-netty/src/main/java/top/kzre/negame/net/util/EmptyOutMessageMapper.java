package top.kzre.negame.net.util;

import top.kzre.neframework.common.Empty;
import top.kzre.neframework.network.MessageMapper;

public class EmptyOutMessageMapper implements MessageMapper<Void, Empty> {

    @Override
    public byte[] serializeOutMessage(Void data) {
        return new byte[0];
    }

    @Override
    public Empty deserializeInMessage(byte[] body) {
        return Empty.value;
    }
}
