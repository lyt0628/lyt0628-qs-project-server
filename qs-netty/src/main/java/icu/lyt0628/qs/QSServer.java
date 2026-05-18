//package icu.lyt0628.qs;
//
//import icu.lyt0628.qs.config.NEServerConfig;
//import io.netty.bootstrap.ServerBootstrap;
//import io.netty.channel.ChannelOption;
//import io.netty.channel.nio.NioEventLoopGroup;
//import io.netty.channel.socket.nio.NioServerSocketChannel;
//import io.netty.handler.logging.LoggingHandler;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.logging.LogLevel;
//import org.springframework.context.ApplicationContext;
//import org.springframework.stereotype.Component;
//
//@Component
//public class QSServer {
//
//    @Autowired
//    NEServerConfig serverConfig;
//    @Autowired
//    ApplicationContext context;
//
//    public void run()
//    {
//        var bossGroup = new NioEventLoopGroup();
//        var workerGroup = new NioEventLoopGroup();
//        try{
//            var b = new ServerBootstrap();
//            b.group(bossGroup, workerGroup)
//                    .channel(NioServerSocketChannel.class)
//                    .option(ChannelOption.SO_BACKLOG, 100)
//                    .handler(new LoggingHandler(String.valueOf(LogLevel.INFO)))
//                    .childHandler(context.getBean(GameChannelInitializer.class));
//
//            // 绑定端口，阻塞等待
//            var f = b.bind(8081).sync();
//
//            // 等待关闭
//            f.channel().closeFuture().sync();
//
//        } catch (InterruptedException e) {
//            throw new RuntimeException(e);
//        } finally {
//            bossGroup.shutdownGracefully();
//            workerGroup.shutdownGracefully();
//        }
//    }
//}
