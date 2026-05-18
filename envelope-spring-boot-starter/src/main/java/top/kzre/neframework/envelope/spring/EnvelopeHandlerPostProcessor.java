package top.kzre.neframework.envelope.spring;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.core.ResolvableType;
import top.kzre.neframework.envelope.*;
import top.kzre.neframework.envelope.spring.annotation.EnvelopeHandler;

/**
 * 处理器注册器：在所有单例 Bean 初始化完毕后，扫描带有 @EnvelopeHandler 注解的 Bean 并注册。
 * 避免了 BeanPostProcessor 导致的早期依赖问题。
 */
@Slf4j
public class EnvelopeHandlerPostProcessor implements SmartInitializingSingleton {

    @Autowired
    private ApplicationContext applicationContext;



    @SuppressWarnings("unchecked")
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

            // 解析泛型参数：提取 TReq, TResp
            ResolvableType handlerType = ResolvableType.forClass(beanClass)
                    .as(IServerRequestHandler.class);
            if (handlerType == ResolvableType.NONE) {
                handlerType = ResolvableType.forClass(beanClass)
                        .as(IServerStreamRequestHandler.class);
            }
            if (handlerType == ResolvableType.NONE) {
                throw new IllegalStateException("Cannot resolve handler interface for " + beanClass);
            }
            Class<?> reqType = handlerType.getGeneric(0).resolve();
            Class<?> respType = handlerType.getGeneric(1).resolve();

            IMessageMapper<?, ?> mapper = findMapper(reqType, respType, ann);

            boolean isStream = IServerStreamRequestHandler.class.isAssignableFrom(beanClass);
            boolean isSingle = IServerRequestHandler.class.isAssignableFrom(beanClass);
            if(!isSingle && isStream){
                log.warn("Envelope handler that not implement any handler interface: messageType={}, handler={}, mapper={}",
                        messageType, beanClass.getSimpleName(), mapper.getClass().getSimpleName());
                continue;
            }
            if (isStream) {
                registry.registerStream(messageType, (IServerStreamRequestHandler) bean, mapper);
            }
            if(isSingle){
                registry.register(messageType, (IServerRequestHandler) bean, mapper);
            }

            log.info("Registered Envelope handler: messageType={}, handler={}, mapper={}, stream={}",
                    messageType, beanClass.getSimpleName(), mapper.getClass().getSimpleName(), isStream);
        }
    }

    private IMessageMapper<?, ?> findMapper(Class<?> reqType, Class<?> respType, EnvelopeHandler ann) {
        if (ann.mapperClass() != void.class) {
            Object mapperObj = applicationContext.getBean(ann.mapperClass());
            if (!(mapperObj instanceof IMessageMapper)) {
                throw new IllegalArgumentException("mapperClass must implement IMessageMapper");
            }
            return (IMessageMapper<?, ?>) mapperObj;
        }
        ResolvableType targetType = ResolvableType.forClassWithGenerics(IMessageMapper.class, respType, reqType);
        String[] names = applicationContext.getBeanNamesForType(targetType);
        if (names.length == 0)
            throw new IllegalStateException("No matching mapper found, specify mapperClass or register a bean");
        if (names.length > 1)
            throw new IllegalStateException("Multiple matching mappers found, specify mapperClass to disambiguate");
        return (IMessageMapper<?, ?>) applicationContext.getBean(names[0]);
    }
}