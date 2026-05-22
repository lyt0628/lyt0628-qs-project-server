package top.kzre.neframework.envelope.spring;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import top.kzre.neframework.envelope.DefaultRequestHandlerRegistry;
import top.kzre.neframework.envelope.IMessageMapper;
import top.kzre.neframework.envelope.IServerRequestHandler;
import top.kzre.neframework.envelope.IServerStreamRequestHandler;
import top.kzre.neframework.envelope.spring.annotation.EnvelopeHandler;
import top.kzre.neframework.envelope.spring.util.EnvelopeReflectionUtils;

@Slf4j
public class EnvelopeHandlerPostProcessor implements SmartInitializingSingleton {

    @Autowired
    private ApplicationContext applicationContext;

    @Override
    public void afterSingletonsInstantiated() {
        DefaultRequestHandlerRegistry registry = applicationContext.getBean(DefaultRequestHandlerRegistry.class);
        String[] beanNames = applicationContext.getBeanDefinitionNames();
        for (String beanName : beanNames) {
            Object bean = applicationContext.getBean(beanName);
            Class<?> beanClass = bean.getClass();
            EnvelopeHandler ann = beanClass.getAnnotation(EnvelopeHandler.class);
            if (ann == null) continue;

            int messageType = ann.messageType();

            // 解析泛型（支持 IServerRequestHandler 和 IServerStreamRequestHandler）
            Class<?>[] generics;
            if (IServerStreamRequestHandler.class.isAssignableFrom(beanClass)) {
                generics = EnvelopeReflectionUtils.resolveHandlerGenerics(beanClass, IServerStreamRequestHandler.class);
            } else if (IServerRequestHandler.class.isAssignableFrom(beanClass)) {
                generics = EnvelopeReflectionUtils.resolveHandlerGenerics(beanClass, IServerRequestHandler.class);
            } else {
                log.warn("Envelope handler that does not implement any handler interface: {}", beanClass);
                continue;
            }
            Class<?> reqType = generics[0];
            Class<?> respType = generics[1];

            IMessageMapper<?, ?> mapper = EnvelopeReflectionUtils.findMapper(
                    applicationContext, ann, reqType, respType);

            boolean isStream = IServerStreamRequestHandler.class.isAssignableFrom(beanClass);
            if (isStream) {
                registry.registerStream(messageType, (IServerStreamRequestHandler) bean, mapper);
            } else {
                registry.register(messageType, (IServerRequestHandler) bean, mapper);
            }

            log.info("Registered Envelope handler: messageType={}, handler={}, mapper={}, stream={}",
                    messageType, beanClass.getSimpleName(), mapper.getClass().getSimpleName(), isStream);
        }
    }
}