package icu.lyt0628.qs;


import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 游戏内 protobuf api 后台应用，游戏的主服务器
 *
 * TODO 分布式做游戏服务器. 分散用户而不是分散地图.
 */
@Slf4j
@SpringBootApplication
@EnableScheduling
public class QSApplication {

    public static void main(String[] args) {
        //启动 Spring 容器
        var context = SpringApplication.run(QSApplication.class, args);



        // 启动 Netty 服务器
        var server = context.getBean(QSServer.class);
        server.run();

    }
}
