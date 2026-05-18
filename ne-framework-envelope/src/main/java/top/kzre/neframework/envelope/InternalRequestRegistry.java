package top.kzre.neframework.envelope;

public interface InternalRequestRegistry {

    boolean tryGetExecutor(Class<?> requestType, RequestExecutor[] holder);

    boolean tryGetExecutor(int messageType, RequestExecutor[] holder);
}
