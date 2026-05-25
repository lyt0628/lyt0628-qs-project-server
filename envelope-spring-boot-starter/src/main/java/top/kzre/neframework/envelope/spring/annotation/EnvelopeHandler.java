package top.kzre.neframework.envelope.spring.annotation;

import org.springframework.stereotype.Component;

import java.lang.annotation.*;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Component
public @interface EnvelopeHandler {
    /**
     * 消息类型 ID
     */
    int messageType();


    /**
     * 指定映射器类。该类必须实现 IMessageMapper 接口。
     * 若未指定（默认 void.class），则从 Spring 容器中根据泛型匹配查找。
     */
    Class<?> mapperClass() default void.class;
}