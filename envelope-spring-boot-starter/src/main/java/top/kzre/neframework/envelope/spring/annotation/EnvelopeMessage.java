package top.kzre.neframework.envelope.spring.annotation;

import org.springframework.stereotype.Component;
import top.kzre.neframework.envelope.IMessageMapper;

import java.lang.annotation.*;

/**
 * 标记一个类为消息映射器。
 * 要求实现 {@link IMessageMapper} 接口。
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Component
public @interface EnvelopeMessage {
}