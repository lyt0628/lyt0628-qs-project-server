package top.kzre.neframework.envelope.spring;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.logging.LogLevel;
import io.netty.handler.logging.LoggingHandler;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;
import top.kzre.neframework.envelope.DefaultRequestHandlerRegistry;
import top.kzre.neframework.envelope.DefaultRequestRegistry;
import top.kzre.neframework.envelope.ServerDispatchHandler;
import top.kzre.neframework.envelope.protocol.EnvelopeFrameDecoder;
import top.kzre.neframework.envelope.protocol.EnvelopeFrameEncoder;

@Configuration
@EnableConfigurationProperties(EnvelopeServerProperties.class)
public class EnvelopeServerAutoConfiguration {

    @Autowired
    private EnvelopeServerProperties properties;

    /**
     * 显式注册处理器后置处理器，确保它被 Spring 容器管理。
     */
    @Bean
    public static EnvelopeHandlerPostProcessor envelopeHandlerPostProcessor() {
        return new EnvelopeHandlerPostProcessor();
    }

    @Bean
    public static RequestMessageBeanPostProcessor requestMessageBeanPostProcessor() {
        return new RequestMessageBeanPostProcessor();
    }

    /**
     * 全局唯一请求注册表，供用户通过 @Bean 注册处理器
     */
    @Bean
    public DefaultRequestHandlerRegistry requestHandlerRegistry() {
        return new DefaultRequestHandlerRegistry();
    }

    /**
     * 分发器，依赖注册表
     */
    @Scope("prototype")
    @Bean
    public ServerDispatchHandler serverDispatchHandler(DefaultRequestHandlerRegistry registry) {
        return new ServerDispatchHandler(registry);
    }

    @Bean
    public DefaultRequestRegistry requestRegistry() {
        return new DefaultRequestRegistry();
    }

    /**
     * 启动 Netty 服务器
     */
    @Bean(initMethod = "start", destroyMethod = "stop")
    public EnvelopeNettyServer envelopeNettyServer(ApplicationContext context) {
        return new EnvelopeNettyServer(properties, context);
    }

    // 内部类，封装 Netty 生命周期
    public static class EnvelopeNettyServer {
        private final EnvelopeServerProperties props;
        private final ApplicationContext context;
        //        private final ServerDispatchHandler dispatchHandler;
        private EventLoopGroup bossGroup;
        private EventLoopGroup workerGroup;
        private ChannelFuture channelFuture;

        public EnvelopeNettyServer(EnvelopeServerProperties props, ApplicationContext context) {
            this.props = props;
//            this.dispatchHandler = dispatchHandler;
            this.context = context;
        }

        public void start() throws InterruptedException {
            bossGroup = new NioEventLoopGroup(props.getBossThreads());
            workerGroup = new NioEventLoopGroup(props.getWorkerThreads());
            ServerBootstrap b = new ServerBootstrap();
            b.group(bossGroup, workerGroup)
                    .channel(NioServerSocketChannel.class)
                    .handler(new LoggingHandler(LogLevel.INFO))
                    .childHandler(new ChannelInitializer<Channel>() {
                        @Override
                        protected void initChannel(Channel ch) {
                            ch.pipeline()
                                    .addLast(new EnvelopeFrameDecoder())
                                    .addLast(new EnvelopeFrameEncoder())
                                    .addLast(context.getBean(ServerDispatchHandler.class));
                        }
                    });
            channelFuture = b.bind(props.getPort()).sync();
        }

        @PreDestroy
        public void stop() {
            if (channelFuture != null) {
                channelFuture.channel().close().awaitUninterruptibly(2000);
            }
            if (bossGroup != null) bossGroup.shutdownGracefully();
            if (workerGroup != null) workerGroup.shutdownGracefully();
        }
    }
}