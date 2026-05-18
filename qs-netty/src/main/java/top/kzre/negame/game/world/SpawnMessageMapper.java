package top.kzre.negame.game.world;

import com.google.protobuf.InvalidProtocolBufferException;
import top.kzre.neframework.envelope.IMessageMapper;
import top.kzre.neframework.envelope.spring.annotation.RequestMessage;
import top.kzre.neframework.network.MessageMapper;
import top.kzre.negame.messages.MessageType;
import top.kzre.negame.messages.msg.entity.v1.SpawnNotify;
import top.kzre.negame.messages.msg.entity.v1.SpawnNotifyAck;

@RequestMessage(messageType = MessageType.SC_SPAWN, stream = false)
public class SpawnMessageMapper implements IMessageMapper<SpawnNotify, SpawnNotifyAck> {
    @Override
    public byte[] serializeOutMessage(top.kzre.negame.messages.msg.entity.v1.SpawnNotify data) {
        return data.toByteArray();
    }

    @Override
    public SpawnNotifyAck deserializeInMessage(byte[] body) {
        try {
            return SpawnNotifyAck.parseFrom(body);
        } catch (InvalidProtocolBufferException e) {
            throw new RuntimeException(e);
        }
    }
}
