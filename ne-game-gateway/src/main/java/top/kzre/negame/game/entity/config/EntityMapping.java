package top.kzre.negame.game.entity.config;

import org.springframework.stereotype.Component;

import java.lang.annotation.*;

/**
 * 标识一个 {@link EntityMapping} 实现类所负责的实体类型。
 * 与 Spring 的 {@link org.springframework.stereotype.Component} 搭配使用，
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Component
public @interface EntityMapping {
    /**
     * 该构建器支持的实体类型数组
     */
    String[] value();
}
