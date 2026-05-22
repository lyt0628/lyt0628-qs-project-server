package top.kzre.neframework.envelope;

import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandlerContext;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Sinks;
import top.kzre.neframework.envelope.constant.EnvelopeFlags;
import top.kzre.neframework.envelope.protocol.Envelope;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
class ChannelRequestSender implements RequestSender, StreamRequestSender {
    private final Map<Short, Sinks.One<Envelope>> pendingRequests = new ConcurrentHashMap<>();
    private final Map<Short, Sinks.Many<Envelope>> pendingStreams = new ConcurrentHashMap<>();
    private final AtomicInteger nextSequence = new AtomicInteger(0);


    private final ChannelHandlerContext channelHandlerContext;

    ChannelRequestSender(ChannelHandlerContext channelHandlerContext) {
        this.channelHandlerContext = channelHandlerContext;
    }

    private short nextSeq() {
        int val = nextSequence.getAndIncrement();
        return getLowerShort(val);
    }

    private static short getLowerShort(int val) {
        return (short) (val & 0xFFFF);
    }

    public void cancelAll(Throwable cause) {
        pendingRequests.values().forEach(sink -> sink.tryEmitError(cause));
        pendingStreams.values().forEach(sink -> sink.tryEmitError(cause));
        pendingRequests.clear();
        pendingStreams.clear();
    }

    @Override
    public Mono<Envelope> sendRequest(Envelope envelope) {
        short seq = nextSeq();
        envelope.setSequence(seq);
        envelope.setFlags(EnvelopeFlags.REQUEST_FLAG);

        Sinks.One<Envelope> sink = Sinks.one();
        pendingRequests.put(seq, sink);
        channelHandlerContext.writeAndFlush(envelope).addListener(new ChannelFutureListener() {
            @Override
            public void operationComplete(ChannelFuture channelFuture) throws Exception {
                log.info("send message feature complete. {}", envelope);
            }
        });
        return sink.asMono();
    }

    @Override
    public Flux<Envelope> sendStreamRequest(Envelope envelope) {
        short seq = nextSeq();
        envelope.setSequence(seq);
        envelope.setFlags(EnvelopeFlags.REQUEST_FLAG);

        Sinks.Many<Envelope> sink = Sinks.many().multicast().directBestEffort();
        pendingStreams.put(seq, sink);
        channelHandlerContext.writeAndFlush(envelope);
        return sink.asFlux();
    }

    /**
     * 处理收到的响应包（flags 中无 REQUEST_FLAG 的 Envelope）。
     */
    void onResponse(Envelope envelope) {
        short seq = getLowerShort(envelope.getSequence());

        // 1. 优先匹配单响应
        Sinks.One<Envelope> one = pendingRequests.remove(seq);
        if (one != null) {
            one.tryEmitValue(envelope);
            return;
        }

        // 2. 匹配流响应
        Sinks.Many<Envelope> many = pendingStreams.get(seq);
        if (many != null) {
            many.tryEmitNext(envelope);
            if ((envelope.getFlags() & EnvelopeFlags.END_OF_STREAM_FLAG) != 0) {
                pendingStreams.remove(seq);
                many.tryEmitComplete();
            }
        }
    }
}