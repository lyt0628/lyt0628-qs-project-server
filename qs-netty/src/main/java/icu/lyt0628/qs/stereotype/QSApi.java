package icu.lyt0628.qs.stereotype;

import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.AliasFor;

import java.lang.annotation.*;

/**
 *  请求响应模型的 Api， 服务器中处理请求的组件.
 *  是所有客户端通用的无状态 API
 */
@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Configuration
public @interface QSApi {
    @AliasFor(
            annotation = Configuration.class
    )
    String value() default "";
}
