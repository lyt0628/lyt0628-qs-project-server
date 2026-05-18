package top.kzre.neframework.config;


import org.springframework.stereotype.Component;
import top.kzre.neframework.network.MessageMapper;

import java.lang.annotation.*;

/**
 * 标记一个 {@link RequestMapping} 实现类，使其自动注册到 {@link }。
 * 必须提供消息路径和对应的 {@link MessageMapper} 实现类（有无参构造器）。
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@Inherited
@Documented
@Component
public @interface RequestMapping {

    /** 消息路径 */
    String path();

    /** 对应的 MessageMapper 实现类（必须有无参构造器） */
    Class<? extends MessageMapper<?, ?>> mapperClass();
}