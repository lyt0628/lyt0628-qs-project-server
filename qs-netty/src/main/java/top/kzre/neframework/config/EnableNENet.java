package top.kzre.neframework.config;

import org.springframework.context.annotation.Import;

import java.lang.annotation.*;


@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Import({NEFrameworkNetConfiguration.class,
        NEFrameworkNetPostprocessorConfiguration.class})
public @interface EnableNENet {
}
