package top.kzre.negame.gateway.util;

import com.google.protobuf.Empty;
import io.grpc.stub.StreamObserver;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.function.Consumer;
import java.util.function.Supplier;

public final class GrpcReactorUtils {

    // 私有构造，防止实例化
    private GrpcReactorUtils() {
    }

    /**
     * 适用于服务端会返回单个消息的 gRPC 调用（一元或服务端流式只取首个）。
     * onNext 时触发 Mono 成功，onError 触发错误，onCompleted 无额外操作。
     */
    public static <T> Mono<T> toMono(Consumer<StreamObserver<T>> grpcCall) {
        return Mono.create(sink -> grpcCall.accept(new StreamObserver<T>() {
            @Override
            public void onNext(T value) {
                sink.success(value);
            }

            @Override
            public void onError(Throwable t) {
                sink.error(t);
            }

            @Override
            public void onCompleted() {
                // onNext 已调用 success，此处不会重复触发
            }
        }));
    }

    /**
     * 适用于返回 Empty 的一元调用，通过 onCompleted 表示成功。
     * 最终得到 Mono&lt;Void&gt;。
     */
    public static Mono<Void> toEmptyMono(Consumer<StreamObserver<Empty>> grpcCall) {
        return Mono.<Void>create(sink -> grpcCall.accept(new StreamObserver<Empty>() {
            @Override
            public void onNext(Empty value) {
                // 忽略
            }

            @Override
            public void onError(Throwable t) {
                sink.error(t);
            }

            @Override
            public void onCompleted() {
                sink.success();
            }
        }));
    }

    /**
     * 适用于服务端流式调用，将每个 onNext 元素发射到 Flux，onCompleted 时完成流。
     */
    public static <T> Flux<T> toFlux(Consumer<StreamObserver<T>> grpcCall) {
        return Flux.create(sink -> grpcCall.accept(new StreamObserver<T>() {
            @Override
            public void onNext(T value) {
                sink.next(value);
            }

            @Override
            public void onError(Throwable t) {
                sink.error(t);
            }

            @Override
            public void onCompleted() {
                sink.complete();
            }
        }));
    }

    // ---------- 阻塞调用转 Mono（在 boundedElastic 线程执行）----------
    public static <T> Mono<T> fromBlockingCall(Supplier<T> blockingCall) {
        return Mono.fromCallable(blockingCall::get)
                .subscribeOn(Schedulers.boundedElastic());
    }
}