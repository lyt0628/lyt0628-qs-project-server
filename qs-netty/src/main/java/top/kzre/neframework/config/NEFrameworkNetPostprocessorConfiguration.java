package top.kzre.neframework.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import top.kzre.neframework.network.MessageMapperRegistry;
import top.kzre.neframework.network.RequestHandlerRegistry;
import top.kzre.neframework.config.RequestHandlerPostProcessor;
import top.kzre.neframework.config.MessageMapperPostProcessor;
import top.kzre.neframework.network.StreamHandlerRegistry;

/**
 * 注册框架级的 BeanPostProcessor，确保后置处理器能被 Spring 容器发现并执行。
 * 由于这些类位于框架包下，用户可能不会扫描到它们，因此通过显式 @Bean 声明。
 */
@Configuration
public class NEFrameworkNetPostprocessorConfiguration {

    @Bean
    public RequestHandlerPostProcessor requestHandlerPostProcessor(RequestHandlerRegistry requestHandlerRegistry,
                                                                   StreamHandlerRegistry streamHandlerRegistry) {
        return new RequestHandlerPostProcessor(requestHandlerRegistry, streamHandlerRegistry);
    }

    @Bean
    public MessageMapperPostProcessor messageMapperPostProcessor(MessageMapperRegistry registry) {
        return new MessageMapperPostProcessor(registry);
    }
}