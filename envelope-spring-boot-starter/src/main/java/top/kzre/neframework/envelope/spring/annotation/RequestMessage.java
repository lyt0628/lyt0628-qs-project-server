package top.kzre.neframework.envelope.spring.annotation;

import org.springframework.stereotype.Component;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 标记一个 IMessageMapper 实现类需要自动注册到 RequestRegistry。
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Component
public @interface RequestMessage {
    /**
     * 消息类型编号
     */
    short messageType();

    /**
     * 是否为流式消息，默认否
     */
    boolean stream() default false;
}