package top.kzre.negame.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import top.kzre.neframework.network.RequestContext;

@Slf4j
@Aspect
@Component
public class RequestHandlerAspect {

    /**
     * 拦截所有实现 RequestHandler 接口的 handle 方法。
     * 使用宽泛的 execution 表达式，避免参数绑定导致类型不匹配。
     */
    @Around("execution(* top.kzre.neframework.network.RequestHandler+.handle(..))")
    public Object logRequestHandle(ProceedingJoinPoint joinPoint) throws Throwable {
        String handlerName = joinPoint.getTarget().getClass().getSimpleName();

        // 从 joinPoint 中提取参数，安全处理 null 和类型
        Object[] args = joinPoint.getArgs();
        Object msg = args.length > 0 ? args[0] : null;
        RequestContext context = null;
        if (args.length > 1 && args[1] instanceof RequestContext) {
            context = (RequestContext) args[1];
        }

        String path = context != null ? context.getPath() : "unknown";
        String tag = context != null ? context.getTag() : "unknown";

        log.info("[RequestHandler] {} | path={}, tag={} | request={}",
                handlerName, path, tag, msg != null ? msg.getClass().getSimpleName() : "null");

        long start = System.currentTimeMillis();
        try {
            Object result = joinPoint.proceed();
            long elapsed = System.currentTimeMillis() - start;
            log.info("[RequestHandler] {} | path={}, tag={} | completed in {}ms",
                    handlerName, path, tag, elapsed);
            return result;
        } catch (Exception e) {
            long elapsed = System.currentTimeMillis() - start;
            log.error("[RequestHandler] {} | path={}, tag={} | failed after {}ms: {}",
                    handlerName, path, tag, elapsed, e.getMessage(), e);
            throw e;
        }
    }
}