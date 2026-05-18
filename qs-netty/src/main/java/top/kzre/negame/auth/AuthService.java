package top.kzre.negame.auth;


import icu.lyt0628.qs.core.service.player.PlayerCharacterService;
import icu.lyt0628.qs.model.player.Player;
import icu.lyt0628.qs.repo.PlayerRepo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationContext;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.statemachine.StateMachine;
import org.springframework.statemachine.config.StateMachineFactory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Sinks;

import reactor.core.scheduler.Schedulers;
import top.kzre.neframework.core.Entity;
import top.kzre.negame.abstraction.auth.PlayerLogupEvent;
import top.kzre.negame.abstraction.auth.PlayerLogupEventSource;
import top.kzre.negame.auth.model.LoginData;
import top.kzre.negame.auth.model.LogupData;
import top.kzre.negame.auth.util.PasswordUtils;
import top.kzre.negame.config.ClientEvent;
import top.kzre.negame.config.ClientState;
import top.kzre.negame.constant.GameStateMachineHeaderKeys;
import top.kzre.negame.game.player.component.PlayerSessionComponent;
import top.kzre.negame.game.player.domain.DefaultPlayer;
import top.kzre.negame.util.GameStateMachineHolder;

import java.time.Instant;
import java.util.UUID;

@Slf4j
@Service
public class AuthService implements PlayerLogupEventSource {

    private final Sinks.Many<PlayerLogupEvent> logupEventSink = Sinks.many().multicast().directAllOrNothing();

    private final PlayerRepo playerRepo;
    private final StateMachineFactory<ClientState, ClientEvent> stateMachineFactory;
    public AuthService(PlayerRepo playerRepo, StateMachineFactory<ClientState, ClientEvent> stateMachineFactory) {
        this.playerRepo = playerRepo;

        this.stateMachineFactory = stateMachineFactory;
    }

    /**
     * 注册新账号。
     * 检查用户名是否已存在，不存在则创建玩家并存储加密后的密码。
     * 注册成功后不自动登录，客户端需另行调用 login。
     */
    public Mono<Void> logup(LogupData data) {
        // 基本空值校验
        if (data.getUsername() == null || data.getUsername().isBlank()) {
            return Mono.error(new IllegalArgumentException("用户名不能为空"));
        }
        if (data.getPassword() == null || data.getPassword().length() < 6) {
            return Mono.error(new IllegalArgumentException("密码长度不能少于6位"));
        }

        return playerRepo.findByUsername(data.getUsername())
                .flatMap(existing -> {
                    log.warn("注册失败：用户名 {} 已存在", data.getUsername());
                    return Mono.error(new RuntimeException("用户名已存在"));
                })
                .switchIfEmpty(Mono.defer(() -> {
                    // 生成 UUID 作为主键
                    String id = UUID.randomUUID().toString();
                    // 昵称可为空，若未提供则使用用户名
                    String nickname = UUID.randomUUID().toString();
                    // 加密密码
                    String hashed = PasswordUtils.hash(data.getPassword());

                    Player player = new Player(
                            id,
                            data.getUsername(),   // username 过渡期仍使用
                            nickname,
                            hashed,
                            Instant.now(),
                            null                  // updatedAt 首次创建为空
                    );

                    return playerRepo.save(player)
                            .doOnSuccess(v -> log.info("注册成功：用户名={}, id={}", data.getUsername(), id))
                            .doOnNext(saved->logupEventSink.emitNext(new PlayerLogupEvent(saved.getId()),
                                    ((signalType, emitResult) -> {
                                        if(emitResult.isFailure()){
                                            log.error("failed to initialize player resource.{}", player.getId());
                                        }
                                        return true; // 初始化失败不影响后续流程
                                    } )));
                })).then();
    }

    /**
     * 登录：验证密码，成功则向客户端状态机发送 Login 事件。
     *
     * @param client 客户端实体（已建立连接并处于 HasConnected 状态）
     * @param data   登录请求数据
     * @return 登录成功完成，否则返回错误
     */
    public Mono<Void> login(Entity client, LoginData data) {
        // 1. 基本校验和组件获取
        return validateCredentials(data)
                .then(Mono.fromCallable(() -> client.getOrAddComponent(PlayerSessionComponent.class, PlayerSessionComponent::new)))
                // 2. 根据用户名查找玩家
                .flatMap(playerSession -> findPlayer(data)
                        // 3. 验证密码
                        .flatMap(player -> verifyPassword(data, player))
                        // 4. 构建玩家域对象并登录会话
                        .flatMap(player -> {
                            DefaultPlayer defaultPlayer = new DefaultPlayer(player.getId());
                            return playerSession.login(defaultPlayer)
                                    .thenReturn(player);  // 传递原始 player 对象
                        })
                        // 5. 发送状态机事件
                        .flatMap(player -> sendLoginEvent(client, player))
                )
                .doOnSuccess(v -> log.info("登录流程成功完成"))
                .doOnError(ex -> log.error("登录失败: {}", ex.getMessage(), ex));
    }

    // 1. 校验用户名和密码非空
    private Mono<Void> validateCredentials(LoginData data) {
        if (data.getUsername() == null || data.getUsername().isBlank()) {
            return Mono.error(new IllegalArgumentException("用户名不能为空"));
        }
        if (data.getPassword() == null || data.getPassword().isBlank()) {
            return Mono.error(new IllegalArgumentException("密码不能为空"));
        }
        return Mono.empty();
    }

    // 2. 查找玩家，不存在则返回错误
    private Mono<Player> findPlayer(LoginData data) {
        return playerRepo.findByUsername(data.getUsername())
                .switchIfEmpty(Mono.defer(() -> {
                    log.warn("登录失败，用户不存在：{}", data.getUsername());
                    return Mono.error(new RuntimeException("用户不存在"));
                }));
    }

    // 3. 校验密码
    private Mono<Player> verifyPassword(LoginData data, Player player) {
        if (PasswordUtils.verify(data.getPassword(), player.getPasswordHash())) {
            log.info("密码验证成功，玩家={}", player.getId());
            return Mono.just(player);
        } else {
            log.warn("密码错误，玩家={}", player.getId());
            return Mono.error(new RuntimeException("密码错误"));
        }
    }

    // 5. 发送状态机 HAS_LOGIN 事件
    private Mono<Void> sendLoginEvent(Entity client, Player player) {

        return Mono.fromCallable(() -> stateMachineFactory.getStateMachine("CLIENT_STATE_MACHINE"))
                // getStateMachine 会阻塞，我们调度到 线程池中进行，避免阻塞Netty IO 线程
                .subscribeOn(Schedulers.boundedElastic())
                .flatMap(sm->{
                    client.addComponent(new GameStateMachineHolder(sm));

                    return sm.startReactively()
                            .then(sm.sendEvent(Mono.just(MessageBuilder.withPayload(ClientEvent.HAS_CONNECTED)
                                            .setHeader(GameStateMachineHeaderKeys.CLIENT, client)
                                            .build()))
                                    .doOnNext(v -> log.info("登录成功，玩家={}", player.getId()))
                                    .then())
                            .then(sm.sendEvent(Mono.just(MessageBuilder.withPayload(ClientEvent.HAS_LOGIN)
                                            .build()))
                                    .doOnNext(v -> log.info("登录成功，玩家={}", player.getId()))
                                    .then());
                });
    }

    public Mono<Void> logout(Entity client) {
        // 1. 获取状态机持有者组件
        top.kzre.negame.util.GameStateMachineHolder holder = client.requireComponent(top.kzre.negame.util.GameStateMachineHolder.class);
        if (holder == null) {
            log.warn("登出失败：客户端实体缺少状态机组件");
            return Mono.error(new IllegalStateException("客户端缺少状态机组件"));
        }

        StateMachine<ClientState, ClientEvent> sm = holder.getStateMachine();
        if (sm == null) {
            log.warn("登出失败：状态机未初始化");
            return Mono.error(new IllegalStateException("状态机未初始化"));
        }

        // 2. 发送 Logout 事件，并等待处理完成
        return sm.sendEvent(Mono.just(MessageBuilder.withPayload(ClientEvent.LOGOUT).build()))
                .doOnNext(result -> log.info("登出事件发送成功"))
                .then()
                .onErrorResume(error -> {
                    log.error("登出失败：{}", error.getMessage());
                    return Mono.error(new RuntimeException("登出失败：" + error.getMessage()));
                });
    }

    @Override
    public Flux<PlayerLogupEvent> logupEvents() {
        return logupEventSink.asFlux();
    }
}