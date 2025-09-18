package icu.lyt0628.qs;


import icu.lyt0628.qs.proto.GameReq;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.socket.SocketChannel;
import io.netty.handler.codec.protobuf.ProtobufDecoder;
import io.netty.handler.codec.protobuf.ProtobufEncoder;
import io.netty.handler.codec.protobuf.ProtobufVarint32FrameDecoder;
import io.netty.handler.codec.protobuf.ProtobufVarint32LengthFieldPrepender;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;


@Component
@Scope("prototype")
public class GameChannelInitializer extends ChannelInitializer<SocketChannel> {

    @Autowired
    ApplicationContext context;


    @Override
    protected void initChannel(SocketChannel socketChannel) {
        socketChannel.pipeline()
                //  解码 Varint32
                .addLast(new ProtobufVarint32FrameDecoder())
                // 解码 Proto
                .addLast(new ProtobufDecoder(
                        GameReq.getDefaultInstance()
                ))
                // 编码Varint32
                .addLast(new ProtobufVarint32LengthFieldPrepender())
                // 编码Proto
                .addLast(new ProtobufEncoder())
                // 业务处理器
                .addLast(context.getBean(StreamMessageHandler.class))
                .addLast(context.getBean(RequestMessageHandler.class));
    }
}
