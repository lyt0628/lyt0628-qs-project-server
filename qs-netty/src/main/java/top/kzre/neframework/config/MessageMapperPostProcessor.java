package top.kzre.neframework.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.statemachine.config.EnableStateMachine;
import org.springframework.stereotype.Component;
import top.kzre.neframework.network.MessageMapperRegistry;

/**
 * 自动注册带有 @MessageMapper 注解的 MessageMapper 实例到 MessageMapperRegistry。
 */
@Slf4j
public class MessageMapperPostProcessor implements BeanPostProcessor {


    private final MessageMapperRegistry registry;

    public MessageMapperPostProcessor(MessageMapperRegistry registry) {
        this.registry = registry;
    }

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
        Class<?> beanClass = bean.getClass();
        if (beanClass.isAnnotationPresent(MessageMapping.class)) {
            if (!(bean instanceof top.kzre.neframework.network.MessageMapper)) {
                log.error("Bean '{}' annotated with @MessageMapper must implement MessageMapper", beanName);
                throw new IllegalStateException("Bean " + beanName + " does not implement MessageMapper");
            }

            MessageMapping annotation = beanClass.getAnnotation(MessageMapping.class);
            String path = annotation.path();

            // 注册（泛型警告可安全抑制，类型安全由开发者保证）
            @SuppressWarnings({"unchecked", "rawtypes"})
            MessageMapperRegistry reg = registry;
            reg.register(path, (top.kzre.neframework.network.MessageMapper) bean);

            log.info("Auto-registered MessageMapper: path='{}', mapper={}", path, beanClass.getSimpleName());
        }
        return bean;
    }
}