package top.kzre.neframework.envelope.spring;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.stereotype.Component;
import top.kzre.neframework.envelope.IMessageMapper;
import top.kzre.neframework.envelope.RequestRegistry;
import top.kzre.neframework.envelope.spring.annotation.RequestMessage;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Map;

/**
 * 在所有单例 Bean 初始化完成后，统一扫描标注了 @RequestMessage 的 IMessageMapper 实现类并注册到 RequestRegistry。
 * 相比原 BeanPostProcessor 实现，时机更可控，避免因 Bean 依赖导致的注册遗漏。
 */
@Slf4j
@Component
public class RequestMessageBeanPostProcessor implements SmartInitializingSingleton {

    @Autowired
    private RequestRegistry requestRegistry;

    @Autowired
    private ApplicationContext applicationContext;

    @Override
    public void afterSingletonsInstantiated() {
        Map<String, Object> beans = applicationContext.getBeansWithAnnotation(RequestMessage.class);
        for (Map.Entry<String, Object> entry : beans.entrySet()) {
            String beanName = entry.getKey();
            Object bean = entry.getValue();

            if (!(bean instanceof IMessageMapper)) {
                log.warn("{} 标注了 @RequestMessage 但未实现 IMessageMapper，忽略", beanName);
                continue;
            }

            IMessageMapper<?, ?> mapper = (IMessageMapper<?, ?>) bean;
            RequestMessage annotation = AnnotationUtils.findAnnotation(bean.getClass(), RequestMessage.class);
            short messageType = annotation.messageType();
            boolean stream = annotation.stream();

            Class<?> requestType;
            Class<?> responseType;
            try {
                Type[] types = resolveMapperTypes(bean.getClass());
                requestType = (Class<?>) types[0];
                responseType = (Class<?>) types[1];
            } catch (Exception e) {
                log.error("无法解析 {} 的 IMessageMapper 泛型类型，跳过注册", beanName, e);
                continue;
            }

            // 根据 stream 属性调用不同的注册方法
            if (stream) {
                requestRegistry.registerStream(messageType, requestType, responseType, (IMessageMapper) mapper);
                log.info("注册流消息: messageType={}, request={}, response={}, stream=true",
                        messageType, requestType.getSimpleName(), responseType.getSimpleName());
            } else {
                requestRegistry.register(messageType, requestType, responseType, (IMessageMapper) mapper);
                log.info("注册消息: messageType={}, request={}, response={}, stream=false",
                        messageType, requestType.getSimpleName(), responseType.getSimpleName());
            }
        }
    }

    /**
     * 从实现了 IMessageMapper 的类上解析出 <T, R> 的实际类型。
     */
    private Type[] resolveMapperTypes(Class<?> clazz) {
        for (Type genericInterface : clazz.getGenericInterfaces()) {
            if (genericInterface instanceof ParameterizedType pt) {
                if (pt.getRawType() == IMessageMapper.class) {
                    return pt.getActualTypeArguments();
                }
            }
        }
        // 可能父类实现了 IMessageMapper
        Type superClass = clazz.getGenericSuperclass();
        if (superClass instanceof ParameterizedType pt) {
            if (pt.getRawType() instanceof Class<?> raw && IMessageMapper.class.isAssignableFrom(raw)) {
                return pt.getActualTypeArguments();
            }
        }
        throw new IllegalArgumentException("无法找到 IMessageMapper 的泛型参数");
    }
}