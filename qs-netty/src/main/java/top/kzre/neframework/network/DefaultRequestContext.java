package top.kzre.neframework.network;

import icu.lyt0628.qs.proto.msg.v1.Envelope;
import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public final class DefaultRequestContext implements RequestContext{
    private final String path;
    private final String tag;
    private final long timestamp;
    private final Session session;
    private int errorCode;
    private String errorMessage;
    private boolean hasError;
    public boolean hasError(){
        return hasError;
    }

    public void setError(int errorCode, String errorMessage) {
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
        hasError = true;
    }

    /**
     * 从 {@link Envelope} 创建请求上下文，不设置会话（通常用于不需要会话的场景）。
     *
     * @param envelope 入站信封
     * @return 新的请求上下文实例
     */
    public static DefaultRequestContext of(@NonNull Envelope envelope, Session session) {
        return new DefaultRequestContext(
                envelope.getPath(),
                envelope.getTag(),
                envelope.getTimestamp(),
                session
        );
    }
}
