package top.kzre.neframework.envelope;

public interface StreamClient {
    PushStream openPushStream(int messageType);
}
