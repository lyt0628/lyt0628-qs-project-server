package icu.lyt0628.qs.api.builder;

import icu.lyt0628.qs.api.dto.WorldLoadResult;
import icu.lyt0628.qs.proto.GameReq;
import icu.lyt0628.qs.proto.GameResp;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

/**
 * 大世界加载结果消息.
 * 服务器向客户端发送消息通知加完成.
 * 客户端向服务端报告ACK，
 * 可以在任何时候报告加载失败.然后执行失败策略
 */
@Component
@Scope("prototype")
public class WorldLoadResultSubscriptionBuilder
        extends AbstractSubscriptionBuilder<WorldLoadResult, Object> {
    @Override
    protected String doBuildPath(String parentPath) {
        return parentPath + ".world_load_result";
    }

    @Override
    protected GameResp.Builder doBuildResp(GameResp.Builder builder, Object domain) {
        return builder;
    }

    @Override
    protected WorldLoadResult extractReq(GameReq domain) {
//        var worldLoadResult = domain.getWorldLoadResult();
//        return new WorldLoadResult(worldLoadResult.getResult());
        return null;
    }
}
