package top.kzre.negame.gateway.auth.service;


import icu.lyt0628.qs.core.ClientManager;
import org.springframework.context.ApplicationContext;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import top.kzre.neframework.core.Entity;
import top.kzre.negame.game.player.component.PlayerSessionComponent;
import top.kzre.negame.game.player.domain.DefaultPlayer;
import top.kzre.negame.gateway.config.ClientEvent;
import top.kzre.negame.gateway.rpc.AuthRpcClient;
import top.kzre.negame.gateway.util.GameStateMachineHolder;

/**
 * 用户服务，因为频率高所以用 Protobuf 协议
 */
@Service
public class AuthServiceImpl implements AuthService {
    private final AuthRpcClient authRpcClient;   // 新增

    public AuthServiceImpl(ApplicationContext context,
                           ClientManager clientManager,
                           AuthRpcClient authRpcClient) {
        this.authRpcClient = authRpcClient;
    }

    @Override
    public Mono<Boolean> login(Entity client, String uid, String pwd) {
        return authRpcClient.authenticate(uid, pwd)
                .flatMap(response -> {
                    if (!response.getSuccess()) {
                        return Mono.error(new RuntimeException("认证失败"));
                    }

                    DefaultPlayer player = new DefaultPlayer(response.getPlayer().getPlayerId());

                    PlayerSessionComponent playerComp = client.getOrAddComponent(
                            PlayerSessionComponent.class, PlayerSessionComponent::new);
                    return playerComp.login(player, response.getToken());
                })
                .then(client.getComponentReactively(GameStateMachineHolder.class)
                        .map(GameStateMachineHolder::getStateMachine)
                        .doOnNext(fsm -> {
                            var connected = MessageBuilder.withPayload(ClientEvent.HAS_CONNECTED).build();
                            var hasLogin = MessageBuilder.withPayload(ClientEvent.HAS_LOGIN).build();
                            fsm.sendEvents(Flux.just(connected, hasLogin)).subscribe();
                        })
                        .then(Mono.just(true)));
    }
}
