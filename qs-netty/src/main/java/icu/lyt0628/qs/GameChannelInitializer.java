//package icu.lyt0628.qs;
//
//
//import icu.lyt0628.qs.network.handler.ClientInitializerHandler;
//import icu.lyt0628.qs.network.handler.EnvelopOutBoundCompatHandler;
//import icu.lyt0628.qs.network.handler.EnvelopeInboundCompatHandler;
//import icu.lyt0628.qs.proto.GameReq;
//import io.netty.channel.ChannelInitializer;
//import io.netty.channel.socket.SocketChannel;
//import io.netty.handler.codec.protobuf.ProtobufDecoder;
//import io.netty.handler.codec.protobuf.ProtobufEncoder;
//import io.netty.handler.codec.protobuf.ProtobufVarint32FrameDecoder;
//import io.netty.handler.codec.protobuf.ProtobufVarint32LengthFieldPrepender;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.context.ApplicationContext;
//import org.springframework.context.annotation.Scope;
//import org.springframework.stereotype.Component;
//import top.kzre.neframework.network.handler.ResponseMessageHandler;
//
//
//@Component
//@Scope("prototype")
//public class GameChannelInitializer extends ChannelInitializer<SocketChannel> {
//
//    @Autowired
//    private  ApplicationContext context;
//
//
//    @Override
//    protected void initChannel(SocketChannel socketChannel) {
//        socketChannel.pipeline()
//                //  解码 Varint32
//                .addLast(new ProtobufVarint32FrameDecoder())
//                // 解码 Proto
//                .addLast(new ProtobufDecoder(
//                        GameReq.getDefaultInstance()
//                ))
//                // 编码Varint32
//                .addLast(new ProtobufVarint32LengthFieldPrepender())
//                // 编码Proto
//                .addLast(new ProtobufEncoder())
//                //信封兼容
//                .addLast(new EnvelopeInboundCompatHandler())
//                .addLast(new EnvelopOutBoundCompatHandler())
//                // 客户端环境构建
//                .addLast(context.getBean(ClientInitializerHandler.class))
//
//                // 业务处理器
//                .addLast(context.getBean(StreamMessageHandler.class))
//                .addLast(context.getBean(RequestMessageHandler.class))
//
//                // ========信封处理=====================================
//                .addLast(context.getBean(top.kzre.neframework.network.handler.RequestMessageHandler.class))
//                .addLast(context.getBean(top.kzre.neframework.network.handler.ResponseMessageHandler.class))
//                .addLast(context.getBean(top.kzre.neframework.network.handler.StreamMessageHandler.class));
//    }
//}
