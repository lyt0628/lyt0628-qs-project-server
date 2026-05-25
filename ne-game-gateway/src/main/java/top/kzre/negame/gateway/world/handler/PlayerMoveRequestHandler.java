package top.kzre.negame.gateway.world.handler;

import com.google.common.primitives.Bytes;
import com.google.protobuf.InvalidProtocolBufferException;
import icu.lyt0628.physics.api.math.Vector3;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;
import top.kzre.neframework.core.Entity;
import top.kzre.neframework.envelope.IMessageMapper;
import top.kzre.neframework.envelope.IServerRequestHandler;
import top.kzre.neframework.envelope.RequestContext;
import top.kzre.neframework.envelope.Session;
import top.kzre.neframework.envelope.spring.annotation.EnvelopeHandler;
import top.kzre.negame.abstraction.player.Player;
import top.kzre.negame.abstraction.player.PlayerSession;
import top.kzre.negame.constant.SessionAttrKeys;
import top.kzre.negame.gateway.rpc.WorldGrpcClient;
import top.kzre.negame.gateway.util.SimpleOutBoundProtoMessageMapper;
import top.kzre.negame.messages.MessageType;
import top.kzre.negame.messages.msg.world.v1.PlayerMoveRequest;

import java.util.Arrays;
import java.util.Optional;

@Slf4j
@EnvelopeHandler(messageType = MessageType.CS_MOVE_REQUEST, mapperClass = PlayerMoveRequestHandler.MessageMapper.class)
public class PlayerMoveRequestHandler implements IServerRequestHandler
<PlayerMoveRequest, Void> {
    private final WorldGrpcClient client;

    public PlayerMoveRequestHandler(WorldGrpcClient client) {
        this.client = client;
    }

    @Override
    public Mono<Void> handle(PlayerMoveRequest request, RequestContext context) {
        log.error("accept move request");
        Session session = context.getSession();
        Optional<Entity> clientOpt = session.attr(SessionAttrKeys.CLIENT).get();
        if(clientOpt.isEmpty()){
            log.error("No client entity exists. play move request abort.");
            return Mono.empty();
        }
        Entity client = clientOpt.get();
        Optional<PlayerSession> playerSessionOpt = client.findComponent(PlayerSession.class);
        if(playerSessionOpt.isEmpty()){
            log.error("No playerOpt session exists. abort.");
            return Mono.empty();
        }
        PlayerSession playerSession = playerSessionOpt.get();
        Optional<Player> playerOpt = playerSession.player();
        if(playerOpt.isEmpty()){
            log.warn("no playerOpt login. abort");
            return Mono.empty();
        }
        Player player = playerOpt.get();
        String playerId = player.getPlayerId();

        return this.client.playerMove(playerId, new Vector3(request.getDirectionX(),
                request.getDirectionY(), request.getDirectionZ()),
                request.getIsRun(),
                request.getJump());
    }

    public static class MessageMapper implements IMessageMapper<Void, PlayerMoveRequest>
    {

        @Override
        public byte[] serializeOutMessage(Void message) {
            return new byte[0];
        }

        @Override
        public PlayerMoveRequest deserializeInMessage(byte[] body) {
            try {
                return PlayerMoveRequest.parseFrom(body);
            } catch (InvalidProtocolBufferException e) {
                throw new RuntimeException(e);
            }
        }
    }
}
