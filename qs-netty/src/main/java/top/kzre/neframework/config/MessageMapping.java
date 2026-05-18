package top.kzre.neframework.config;

import org.springframework.stereotype.Component;

import java.lang.annotation.*;

/**
 * 标注一个 MessageMapper 实现类，使其自动注册到 MessageMapperRegistry。
 * 必须给出唯一路径，并且类本身实现 MessageMapper 接口。
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@Inherited
@Documented
@Component
public @interface MessageMapping {
    /** 消息路径 */
    String path();
}