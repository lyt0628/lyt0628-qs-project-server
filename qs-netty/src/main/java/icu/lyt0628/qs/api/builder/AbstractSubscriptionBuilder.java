package icu.lyt0628.qs.api.builder;

import icu.lyt0628.qs.api.stream.DefaultStreamSubscription;
import icu.lyt0628.qs.api.stream.DefaultSubscriptionHolder;
import icu.lyt0628.qs.api.stream.ISubscriptionBuilder;
import icu.lyt0628.qs.api.stream.ISubscriptionHolder;
import icu.lyt0628.qs.proto.GameReq;
import icu.lyt0628.qs.proto.GameResp;
import icu.lyt0628.qs.proto.RespType;
import reactor.core.publisher.Sinks;

import java.time.Instant;

/**
 * 等后面搞清楚怎么向 RSocket 一样拓展Spring
 * 就能把这一堆 Builder 丢到抽象之下了
 *
 * 这个模式的 请求和响应消息完全剥离了.中间脱掉的信息全部拿不回来
 *
 * 类型分级的消息处理，为什么要分级别，存在抽象类型？？
 * @param <TReq>
 * @param <TResp>
 */
public abstract class AbstractSubscriptionBuilder<TReq, TResp>
        implements ISubscriptionBuilder<TReq, TResp> {


    protected String buildPath() {
        var path = "msg";
        return  doBuildPath(path);
    }


    protected abstract String doBuildPath(String parentPath);

    private GameResp buildResp(TResp domain, String path) {
        var builder = GameResp.newBuilder();

        var respHeader = GameResp.RespHeader.newBuilder()
                .setPath(path)
                .setTag("") // Tag 属性没有用到
                .setTimestamp(Instant.now().toEpochMilli())
                .setType(RespType.RESP_TYPE_STREAM)
//                .setEndOfStream(false)
                .build();
        builder.setHeader(respHeader);

        var xBuilder = doBuildResp(builder, domain);

        return  xBuilder.build();
    }


    protected abstract TReq extractReq(GameReq domain);
    protected abstract GameResp.Builder doBuildResp(GameResp.Builder builder, TResp domain);

    @Override
    public ISubscriptionHolder<TReq, TResp> build() {
        var path = buildPath();
        // 我们由api 自己选择是否返回消息，就没办法在这里给它维持上下文
        // 必须由 api 来接收我们的上下文
        Sinks.Many<GameReq> reqSink = Sinks.many().multicast().onBackpressureBuffer();
        var reqFlux = reqSink.asFlux()
                        .map(this::extractReq); // 双向都可以推流的话，没办法保持上下文，需要额外定义工作模式
        Sinks.Many<TResp> respSink = Sinks.many().multicast().onBackpressureBuffer();
        var respFlux = respSink.asFlux().map(resp->buildResp(resp, path));
        var subscription = new DefaultStreamSubscription(path, respFlux, reqSink);

        return new DefaultSubscriptionHolder<>(subscription, reqFlux, respSink);
    }

}
