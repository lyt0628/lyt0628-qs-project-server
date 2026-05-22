package top.kzre.neframework.envelope.spring;

import org.springframework.context.annotation.Import;

import java.lang.annotation.*;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Import(EnvelopeServerAutoConfiguration.class)
public @interface EnableEnvelopeServer {
}