package top.kzre.negame.auth.service;

import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;


import top.kzre.negame.auth.repo.PlayerRepo;
import top.kzre.negame.auth.security.JwtTokenProvider;
import top.kzre.negame.auth.security.PasswordEncoder;
import reactor.core.publisher.Mono;
import top.kzre.negame.authgrpc.proto.AuthServiceGrpc;
import top.kzre.negame.authgrpc.proto.AuthenticateRequest;
import top.kzre.negame.authgrpc.proto.AuthenticateResponse;
import top.kzre.negame.authgrpc.proto.PlayerBaseInfo;

@GrpcService
public class AuthServiceImpl extends AuthServiceGrpc.AuthServiceImplBase {

    private final PlayerRepo playerRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthServiceImpl(PlayerRepo playerRepository,
                           PasswordEncoder passwordEncoder,
                           JwtTokenProvider jwtTokenProvider) {
        this.playerRepository = playerRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @Override
    public void authenticate(AuthenticateRequest request,
                             StreamObserver<AuthenticateResponse> responseObserver) {
        playerRepository.findByUsername(request.getUid())
                .switchIfEmpty(Mono.error(Status.NOT_FOUND
                        .withDescription("账号不存在")
                        .asRuntimeException()))
                .flatMap(player -> {
                    if (!passwordEncoder.matches(request.getPassword(), player.getPasswordHash())) {
                        return Mono.error(Status.UNAUTHENTICATED
                                .withDescription("密码错误")
                                .asRuntimeException());
                    }
                    String token = jwtTokenProvider.generateToken(player.getId());
                    AuthenticateResponse response = AuthenticateResponse.newBuilder()
                            .setSuccess(true)
                            .setToken(token)
                            .setPlayer(PlayerBaseInfo.newBuilder()
                                    .setPlayerId(player.getId())
                                    .setNickname(player.getNickname())
                                    .setLevel(0) // 玩家等级由角色服务管理，这里暂时为0
                                    .build())
                            .build();
                    return Mono.just(response);
                })
                .subscribe(
                        responseObserver::onNext,
                        throwable -> {
                            if (throwable instanceof StatusRuntimeException) {
                                responseObserver.onError(throwable);
                            } else {
                                responseObserver.onError(Status.INTERNAL
                                        .withDescription("服务器内部错误")
                                        .asRuntimeException());
                            }
                        },
                        responseObserver::onCompleted
                );
    }
}