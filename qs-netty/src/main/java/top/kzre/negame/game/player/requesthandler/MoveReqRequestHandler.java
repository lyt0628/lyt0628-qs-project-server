package top.kzre.negame.game.player.requesthandler;

import com.google.protobuf.InvalidProtocolBufferException;
import icu.lyt0628.physics.api.math.Vector3Impl;
import icu.lyt0628.qs.proto.msg.player.v2.MoveReq;
import org.springframework.stereotype.Controller;
import reactor.core.publisher.Mono;
import top.kzre.neframework.core.Entity;
import top.kzre.neframework.network.RequestContext;
import top.kzre.neframework.network.RequestHandler;
import top.kzre.neframework.network.Session;
import top.kzre.neframework.network.SessionAttrKeys;
import top.kzre.neframework.config.RequestMapping;
import top.kzre.neframework.util.Attribute;
import top.kzre.negame.game.player.service.PlayerLocomotionService;

import java.util.Optional;


@RequestMapping(path = "player/move", mapperClass = MoveReqRequestHandler.MessageMapper.class)
public class MoveReqRequestHandler implements RequestHandler<MoveReq, Void> {
    private final PlayerLocomotionService playerLocomotionService;

    public MoveReqRequestHandler(PlayerLocomotionService playerLocomotionService) {
        this.playerLocomotionService = playerLocomotionService;
    }

    @Override
    public Mono<Void> handle(MoveReq msg, RequestContext context) {
        Session session = context.getSession();
        Attribute<Entity> clientAttr = session.attr(SessionAttrKeys.CLIENT);
        Optional<Entity> client = clientAttr.get();
        if (client.isEmpty()) {
            return Mono.error(new IllegalStateException());
        }
        return playerLocomotionService.move(client.get(),
                new Vector3Impl(msg.getDirectionX(), msg.getDirectionY(), msg.getDirectionZ()),
                msg.getIsRunning());
    }

    public static class MessageMapper implements top.kzre.neframework.network.MessageMapper<Void, MoveReq>
    {

        @Override
        public byte[] serializeOutMessage(Void data) {
            throw new UnsupportedOperationException();
        }

        @Override
        public MoveReq deserializeInMessage(byte[] body) {
            MoveReq req;
            try {
                req = MoveReq.parseFrom(body);
            } catch (InvalidProtocolBufferException e) {
                throw new RuntimeException(e);
            }
            return req;
        }
    }
}
