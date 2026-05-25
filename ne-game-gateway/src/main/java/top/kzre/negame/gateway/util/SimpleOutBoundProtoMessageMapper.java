package top.kzre.negame.gateway.util;

import com.google.protobuf.AbstractMessageLite;
import top.kzre.neframework.envelope.IMessageMapper;

public class SimpleOutBoundProtoMessageMapper implements IMessageMapper<AbstractMessageLite, Void> {

    @Override
    public byte[] serializeOutMessage(AbstractMessageLite message) {
        return message.toByteArray();
    }

    @Override
    public Void deserializeInMessage(byte[] body) {
        throw new RuntimeException();
    }
}
