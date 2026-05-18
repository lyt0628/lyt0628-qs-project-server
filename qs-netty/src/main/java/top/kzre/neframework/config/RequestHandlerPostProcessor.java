package top.kzre.neframework.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanPostProcessor;
import top.kzre.neframework.network.MessageMapper;
import top.kzre.neframework.network.RequestHandler;
import top.kzre.neframework.network.RequestHandlerRegistry;
import top.kzre.neframework.network.StreamHandler;
import top.kzre.neframework.network.StreamHandlerRegistry;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 后置处理器，自动将带有 {@link RequestMapping} 注解的 Bean
 * 注册到 {@link RequestHandlerRegistry} 或 {@link StreamHandlerRegistry}。
 *
 * <p>注册规则：
 * <ul>
 *   <li>如果 Bean 实现了 {@link StreamHandler}，则注册到 {@link StreamHandlerRegistry}。</li>
 *   <li>否则如果实现了 {@link RequestHandler}，则注册到 {@link RequestHandlerRegistry}。</li>
 *   <li>两者都没有实现则抛出异常。</li>
 * </ul>
 */
@Slf4j
public class RequestHandlerPostProcessor implements BeanPostProcessor {

    private final RequestHandlerRegistry requestRegistry;
    private final StreamHandlerRegistry streamRegistry;

    // 缓存 Mapper 实例（无状态，可复用）
    private final Map<Class<? extends MessageMapper<?, ?>>, MessageMapper<?, ?>> mapperCache = new ConcurrentHashMap<>();

    public RequestHandlerPostProcessor(RequestHandlerRegistry requestRegistry,
                                       StreamHandlerRegistry streamRegistry) {
        this.requestRegistry = requestRegistry;
        this.streamRegistry = streamRegistry;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
        Class<?> beanClass = bean.getClass();
        if (!beanClass.isAnnotationPresent(RequestMapping.class)) {
            return bean;
        }

        RequestMapping annotation = beanClass.getAnnotation(RequestMapping.class);
        String path = annotation.path();
        Class<? extends MessageMapper<?, ?>> mapperClass = annotation.mapperClass();

        // 获取或创建 Mapper 实例
        MessageMapper<?, ?> mapper = mapperCache.computeIfAbsent(mapperClass, clz -> {
            try {
                return clz.getDeclaredConstructor().newInstance();
            } catch (Exception e) {
                throw new RuntimeException("Failed to instantiate MessageMapper " + clz.getName() +
                        " for bean " + beanName + ". Ensure it has a public no-arg constructor.", e);
            }
        });

        // 按接口类型注册到对应的注册中心
        if (bean instanceof StreamHandler) {
            streamRegistry.register(path, mapper, (StreamHandler) bean);
            log.info("Auto-registered stream handler: path='{}', handler={}, mapper={}",
                    path, beanClass.getSimpleName(), mapperClass.getSimpleName());
        } else if (bean instanceof RequestHandler) {
            requestRegistry.register(path, (RequestHandler) bean, mapper);
            log.info("Auto-registered request handler: path='{}', handler={}, mapper={}",
                    path, beanClass.getSimpleName(), mapperClass.getSimpleName());
        } else {
            log.error("Bean '{}' annotated with @RequestMapping must implement RequestHandler or StreamHandler", beanName);
            throw new IllegalStateException("Bean " + beanName + " does not implement a supported handler interface");
        }

        return bean;
    }
}