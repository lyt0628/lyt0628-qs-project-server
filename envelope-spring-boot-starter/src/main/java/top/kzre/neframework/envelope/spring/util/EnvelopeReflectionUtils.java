package top.kzre.neframework.envelope.spring.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationContext;
import org.springframework.core.ResolvableType;
import top.kzre.neframework.envelope.*;
import top.kzre.neframework.envelope.spring.annotation.EnvelopeHandler;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Arrays;
import java.util.Optional;

/**
 * 通用反射工具：解析泛型、查找 Mapper。
 */
@Slf4j
public final class EnvelopeReflectionUtils {

    private EnvelopeReflectionUtils() {}

    /**
     * 解析 bean 类型所实现的指定接口的泛型参数。
     *
     * @param beanClass       bean 的 Class
     * @param targetInterface 目标接口（如 IServerRequestHandler.class）
     * @return 泛型参数数组，顺序与接口定义一致
     * @throws IllegalArgumentException 如果未找到该接口的泛型实现
     */
    public static Class<?>[] resolveHandlerGenerics(Class<?> beanClass, Class<?> targetInterface) {
        // 优先用 Spring 的 ResolvableType，能处理更复杂的泛型场景
        ResolvableType resolved = ResolvableType.forClass(beanClass).as(targetInterface);
        if (resolved == ResolvableType.NONE) {
            // 回退到原始反射，支持父类继承场景
            return resolveByJdkReflection(beanClass, targetInterface);
        }
        return new Class<?>[]{
                resolved.getGeneric(0).resolve(),
                resolved.getGeneric(1).resolve()
        };
    }

    /**
     * 解析 IMessageMapper<,> 的泛型参数。
     */
    public static Class<?>[] resolveMapperGenerics(Class<?> mapperClass) {
        return resolveByJdkReflection(mapperClass, IMessageMapper.class);
    }

    /**
     * 根据注解和类型查找 IMessageMapper Bean。
     *
     * @param ctx      Spring ApplicationContext
     * @param ann      处理器注解（可从中获取显式指定的 mapperClass）
     * @param reqType  请求类型（某些场景可能用于匹配，当前未使用）
     * @param respType 响应类型
     * @return IMessageMapper 实例
     * @throws IllegalStateException 若找不到或找到多个匹配
     */
    public static IMessageMapper<?, ?> findMapper(
            ApplicationContext ctx, EnvelopeHandler ann, Class<?> reqType, Class<?> respType) {

        // 1. 如果注解中显式指定了 mapperClass
        if (ann.mapperClass() != void.class) {
            Class<?> mapperClass = ann.mapperClass();
            if (!IMessageMapper.class.isAssignableFrom(mapperClass)) {
                throw new IllegalArgumentException("mapperClass must implement IMessageMapper");
            }

            // 1.1 优先尝试使用无参构造直接创建实例
            try {
                Constructor<?> emptyCtor = mapperClass.getDeclaredConstructor();
                emptyCtor.setAccessible(true);
                return (IMessageMapper<?, ?>) emptyCtor.newInstance();
            } catch (NoSuchMethodException e) {
                // 没有无参构造，降级为从 Spring 容器中获取（支持需要依赖注入的 Mapper）
                log.debug("No no-arg constructor found for {}, falling back to container", mapperClass.getName());
            } catch (Exception e) {
                throw new RuntimeException("Failed to instantiate mapper via no-arg constructor: " + mapperClass.getName(), e);
            }

            // 1.2 从容器获取
            Object mapperObj = ctx.getBean(mapperClass);
            if (!(mapperObj instanceof IMessageMapper)) {
                throw new IllegalArgumentException("Bean of class " + mapperClass.getName() + " must implement IMessageMapper");
            }
            return (IMessageMapper<?, ?>) mapperObj;
        }

        // 2. 没有显式指定，按泛型类型 IMessageMapper<respType, reqType> 查找
        ResolvableType targetType = ResolvableType.forClassWithGenerics(
                IMessageMapper.class, respType, reqType);
        String[] names = ctx.getBeanNamesForType(targetType);
        if (names.length == 0) {
            throw new IllegalStateException(
                    "No matching mapper found for " + targetType +
                            ". Specify mapperClass in @EnvelopeHandler or register a bean");
        }
        if (names.length > 1) {
            throw new IllegalStateException(
                    "Multiple matching mappers found for " + targetType +
                            ". Specify mapperClass to disambiguate");
        }
        return (IMessageMapper<?, ?>) ctx.getBean(names[0]);
    }
    // ---------- 内部工具 ----------

    /**
     * 使用 JDK 反射解析目标接口的泛型参数。
     */
    private static Class<?>[] resolveByJdkReflection(Class<?> beanClass, Class<?> targetInterface) {
        // 检查直接实现的接口
        for (Type genericInterface : beanClass.getGenericInterfaces()) {
            if (genericInterface instanceof ParameterizedType pt) {
                if (pt.getRawType() == targetInterface) {
                    return toClassArray(pt.getActualTypeArguments());
                }
            }
        }
        // 检查父类链
        Type superClass = beanClass.getGenericSuperclass();
        while (superClass != null) {
            if (superClass instanceof ParameterizedType pt) {
                if (pt.getRawType() == targetInterface) {
                    return toClassArray(pt.getActualTypeArguments());
                }
                // 继续向上查找
                superClass = ((Class<?>) pt.getRawType()).getGenericSuperclass();
            } else if (superClass instanceof Class<?> clz) {
                // 普通类，检查其接口
                for (Type iface : clz.getGenericInterfaces()) {
                    if (iface instanceof ParameterizedType pt && pt.getRawType() == targetInterface) {
                        return toClassArray(pt.getActualTypeArguments());
                    }
                }
                superClass = clz.getGenericSuperclass();
            } else {
                break;
            }
        }
        throw new IllegalArgumentException(
                "Cannot find generic implementation of " + targetInterface.getName() + " in " + beanClass.getName());
    }

    private static Class<?>[] toClassArray(Type[] types) {
        Class<?>[] result = new Class<?>[types.length];
        for (int i = 0; i < types.length; i++) {
            if (types[i] instanceof Class<?> c) {
                result[i] = c;
            } else if (types[i] instanceof ParameterizedType pt) {
                result[i] = (Class<?>) pt.getRawType();
            } else {
                result[i] = Object.class; // fallback
            }
        }
        return result;
    }
}