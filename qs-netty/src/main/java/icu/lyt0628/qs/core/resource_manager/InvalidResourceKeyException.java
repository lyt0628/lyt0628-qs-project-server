package icu.lyt0628.qs.core.resource_manager;

/**
 * 资源的id对应的资源不存在，或者类型与要求的不匹配
 */
public class InvalidResourceKeyException extends RuntimeException {
    public InvalidResourceKeyException(String message) {
        super(message);
    }
}
