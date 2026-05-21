package top.kzre.negame.gateway.rpc;

import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;
import top.kzre.negame.authgrpc.proto.AuthServiceGrpc;
import top.kzre.negame.authgrpc.proto.AuthenticateRequest;
import top.kzre.negame.authgrpc.proto.AuthenticateResponse;

@Component
public class AuthRpcClient {

    @GrpcClient("auth-service")
    private AuthServiceGrpc.AuthServiceBlockingStub blockingStub;

    public Mono<AuthenticateResponse> authenticate(String uid, String password) {
        return Mono.fromCallable(() -> {
            AuthenticateRequest request = AuthenticateRequest.newBuilder()
                    .setUid(uid)
                    .setPassword(password)
                    .build();
            return blockingStub.authenticate(request);
        }).subscribeOn(Schedulers.boundedElastic());
    }
}