package icu.lyt0628.qs;


import icu.lyt0628.qs.core.resource.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.scheduling.annotation.EnableScheduling;
import top.kzre.neframework.config.EnableNENet;
import top.kzre.neframework.envelope.spring.EnableEnvelopeServer;

/**
 * 游戏内 protobuf api 后台应用，游戏的主服务器
 *
 * TODO: 资源生产
 * 1. 武器
 * 2. 道具
 * 3. Monster
 * 4. 故事线
 * ...杂项
 * 故事流的发放窗口(NPC)
 *
 * 服务器的资源加载
 * 服务器的动画(线性关键帧动画即可)
 * 客户端 MVC，资源迁移到 M部分，武器相关的动画(基本的动作动画)由武器持有
 *
 */
@Slf4j
@SpringBootApplication
@EnableScheduling
@EnableAspectJAutoProxy
@EnableNENet
@EnableEnvelopeServer
@ComponentScan({"icu.lyt0628.qs", "top.kzre.negame"})
public class QSApplication {

    public static void main(String[] args) {
        //启动 Spring 容器
        var context = SpringApplication.run(QSApplication.class, args);

        // 进行一些初始化工作
        initContext(context);


        // 启动 Netty 服务器
//        var server = context.getBean(QSServer.class);
//        server.run();

    }

    public static void initContext(ApplicationContext context) {
        ResourceManager.addResourceLocator(context.getBean(MongoDBResourceLocator.class));
        ResourceManager.addResourceProvider(context.getBean(LocalFileSystemResourceProvider.class));
        ResourceImporter.register(new FBXFileResourceImporter());
    }
}
