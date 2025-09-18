package icu.lyt0628.qs.api.builder;



import icu.lyt0628.qs.proto.GameReq;
import icu.lyt0628.qs.proto.GameResp;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;


/**
 * Hello 报文,类似与三次握手的前两次
 */
@Scope("prototype")
@Component
public class HelloSubscriptionBuilder
                extends AbstractSubscriptionBuilder<Object, Object> {
    @Override
    protected String doBuildPath(String parentPath) {

        return parentPath + ".hello";
    }

    @Override
    protected GameResp.Builder doBuildResp(GameResp.Builder builder, Object domain) {

        return builder;
    }

    @Override
    protected Object extractReq(GameReq req) {
        return new Object();
    }
}
