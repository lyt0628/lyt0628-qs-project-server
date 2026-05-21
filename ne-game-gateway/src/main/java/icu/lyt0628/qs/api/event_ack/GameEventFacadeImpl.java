package icu.lyt0628.qs.api.event_ack;

import icu.lyt0628.qs.proto.GameReq;
import icu.lyt0628.qs.proto.GameResp;
import icu.lyt0628.qs.proto.RespType;
import io.netty.channel.ChannelHandlerContext;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.NotImplementedException;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Sinks;

import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Deprecated
@Slf4j
public class GameEventFacadeImpl
    implements GameEventFacade{
    private final ChannelHandlerContext context;

    private final ConcurrentHashMap<EventKey, Sinks.One<GameReq>> ackMap = new ConcurrentHashMap<>();

    public GameEventFacadeImpl(ChannelHandlerContext context) {
        this.context = context;
    }


    @Override
    public <T, R> Mono<R> send(Mono<GameEvent<T, R>> reqMono) {
        return reqMono.flatMap(req->{
            var convertor = req.getConvertor();
            T data = req.getData();
            String path = req.getPath();
            String tag = UUID.randomUUID().toString();
            GameResp.Builder respBuilder = GameResp.newBuilder();
            respBuilder = convertor.convert(respBuilder, data);

            respBuilder.setHeader(GameResp.RespHeader.newBuilder()
                            .setPath(path)
                            .setTag(tag)
                            .setType(RespType.RESP_TYPE_REQ)
                            .setTimestamp(Instant.now().toEpochMilli())
                    .build());

            Sinks.One<GameReq> emit = Sinks.one();
            Mono<R> retMono = emit.asMono().map(convertor::convert);
            if(req.hasResponse()){
                ackMap.put(new EventKey(path, tag), emit);
            }
            GameResp resp = respBuilder.build();
            // 简单起见，每次调用都flush，确保消息即时发送
            // 如果是在 channel 进入的程序流调用不会有什么问题
            // 但是如果是在事件循环调度的程序流中执行的话，就容易造成消息滞留，发不出去
            context.channel().eventLoop().execute(()-> context.writeAndFlush(resp));

            return retMono;
        });
    }

    public void onResponseMessage(GameReq req)
    {
        var header = req.getHeader();
        var key = new EventKey(header.getPath(), header.getTag());
        if (ackMap.containsKey(key))
        {
            log.info("Receive ack={}", key);
            Sinks.One<GameReq> ackEmit = ackMap.remove(key);
            ackEmit.tryEmitValue(req);
        }
        else
        {
            throw new NotImplementedException("Unknown Response");
        }
    }


    private record EventKey(String path,
                            String tag) {
    }
}
