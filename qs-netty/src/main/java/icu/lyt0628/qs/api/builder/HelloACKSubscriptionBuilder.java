package icu.lyt0628.qs.api.builder;


import icu.lyt0628.qs.proto.GameReq;
import icu.lyt0628.qs.proto.GameResp;
import lombok.Setter;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

/**
 * Hello_ACK 报文, 类似于三次握手的最后一个 ACK
 */
@Component
@Scope("prototype")
@Setter
public class HelloACKSubscriptionBuilder
        extends AbstractSubscriptionBuilder<Object, Object> {
    @Override
    protected String doBuildPath(String parentPath) {
        return parentPath + ".hello_ack";
    }

    @Override
    protected GameResp.Builder doBuildResp(GameResp.Builder builder, Object domain) {
        throw new RuntimeException();
    }


    @Override
    protected Object extractReq(GameReq domain) {

        return new Object();
    }
}
