package top.kzre.neframework.envelope;

public interface RegisteredRequestSenderClient {
    RegisteredRequestSender createRegisteredSender(InternalRequestRegistry registry);
}
