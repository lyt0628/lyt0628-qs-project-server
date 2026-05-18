package top.kzre.neframework.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import top.kzre.neframework.network.DefaultMessageMapperRegistry;
import top.kzre.neframework.network.DefaultRequestHandlerDispatcher;
import top.kzre.neframework.network.DefaultRequestHandlerRegistry;
import top.kzre.neframework.network.DefaultStreamHandlerRegistry;
import top.kzre.neframework.network.handler.RequestMessageHandler;
import top.kzre.neframework.network.handler.ResponseMessageHandler;
import top.kzre.neframework.network.handler.StreamMessageHandler;


@Configuration
public class NEFrameworkNetConfiguration {

    @Bean
    public DefaultMessageMapperRegistry defaultMessageMapperRegistry(){
        return new DefaultMessageMapperRegistry();
    }

    @Bean
    public DefaultRequestHandlerRegistry defaultRequestHandlerRegistry(){
        return new DefaultRequestHandlerRegistry();
    }

    @Bean
    public DefaultRequestHandlerDispatcher requestHandlerDispatcher(DefaultRequestHandlerRegistry registry){
        return new DefaultRequestHandlerDispatcher(registry);
    }

    @Bean
    public RequestMessageHandler defaultRequestMessageHandler(DefaultRequestHandlerDispatcher dispatcher){
        return new RequestMessageHandler(dispatcher);
    }

    @Bean
    public ResponseMessageHandler defaultResponseMessageHandler(){
        return new ResponseMessageHandler();
    }

    @Bean
    public DefaultStreamHandlerRegistry defaultStreamRegistry(){
        return new DefaultStreamHandlerRegistry();
    }

    @Bean
    public StreamMessageHandler defaultStreamMessageHandler(DefaultStreamHandlerRegistry registry){
        return new StreamMessageHandler(registry);
    }

}
