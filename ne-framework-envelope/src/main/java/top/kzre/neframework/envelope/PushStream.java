package top.kzre.neframework.envelope;

public interface PushStream {
    void push(byte[] payload);

    void complete();
}
