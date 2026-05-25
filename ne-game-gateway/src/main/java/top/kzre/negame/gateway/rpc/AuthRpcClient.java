package top.kzre.negame.gateway.rpc;

import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import top.kzre.negame.authgrpc.proto.*;
import top.kzre.negame.gateway.util.GrpcReactorUtils;

@Component
public class AuthRpcClient {

    @GrpcClient("auth-service")
    private AuthServiceGrpc.AuthServiceStub asyncStub;

    public Mono<AuthenticateResponse> authenticate(String uid, String password) {
        AuthenticateRequest request = AuthenticateRequest.newBuilder()
                .setUid(uid)
                .setPassword(password)
                .build();
        return GrpcReactorUtils.toMono(observer -> asyncStub.authenticate(request, observer));
    }
}