package top.kzre.neframework.envelope;

public interface InternalRequestRegistry {
    RequestEntry getRegistration(Class<?> clz);
}
