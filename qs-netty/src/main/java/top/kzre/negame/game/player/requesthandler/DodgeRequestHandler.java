package top.kzre.negame.game.player.requesthandler;

import icu.lyt0628.qs.proto.msg.player.v2.DodgeReq;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Controller;
import reactor.core.publisher.Mono;
import top.kzre.neframework.network.RequestContext;
import top.kzre.neframework.network.RequestHandler;


public class DodgeRequestHandler implements RequestHandler<DodgeReq, Void> {
    @Override
    public Mono<Void> handle(DodgeReq msg, RequestContext context) {
        return null;
    }


}
