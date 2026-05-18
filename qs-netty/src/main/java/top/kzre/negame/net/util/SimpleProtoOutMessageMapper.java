package top.kzre.negame.net.util;

import com.google.protobuf.MessageLite;
import top.kzre.neframework.common.Empty;
import top.kzre.neframework.network.MessageMapper;

public class SimpleProtoOutMessageMapper implements MessageMapper<MessageLite, top.kzre.neframework.common.Empty> {
    public static final SimpleProtoOutMessageMapper instance = new SimpleProtoOutMessageMapper();
    public SimpleProtoOutMessageMapper(){}

    @Override
    public byte[] serializeOutMessage(MessageLite data) {
        return data.toByteArray();
    }

    @Override
    public top.kzre.neframework.common.Empty deserializeInMessage(byte[] body) {
        return Empty.value;
    }
}
