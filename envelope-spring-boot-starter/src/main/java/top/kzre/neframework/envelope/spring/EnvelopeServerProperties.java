package top.kzre.neframework.envelope.spring;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "envelope.server")
public class EnvelopeServerProperties {
    /**
     * 监听端口，默认 9000
     */
    private int port = 9000;
    /**
     * Netty boss 线程数
     */
    private int bossThreads = 1;
    /**
     * Netty worker 线程数
     */
    private int workerThreads = 0; // 0 表示自动（CPU 核数 × 2）

}