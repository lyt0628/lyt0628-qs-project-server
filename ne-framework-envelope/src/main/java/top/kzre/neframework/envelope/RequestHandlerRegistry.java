package top.kzre.neframework.envelope;

public interface RequestHandlerRegistry {
    <TReq, TResp> void register(int messageType,
                                IServerRequestHandler<TReq, TResp> handler,
                                IMessageMapper<TResp, TReq> mapper);

    <TReq, TResp> void registerStream(int messageType,
                                      IServerStreamRequestHandler<TReq, TResp> handler,
                                      IMessageMapper<TResp, TReq> mapper);
}
