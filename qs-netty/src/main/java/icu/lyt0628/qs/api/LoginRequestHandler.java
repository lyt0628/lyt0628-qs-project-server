package icu.lyt0628.qs.api;

import icu.lyt0628.qs.api.dto.LoginReqDto;
import icu.lyt0628.qs.api.dto.LoginResp;
import icu.lyt0628.qs.api.request.GameMessageConvertor;
import icu.lyt0628.qs.api.request.RequestContext;
import icu.lyt0628.qs.api.request.RequestHandler;
import icu.lyt0628.qs.api.request.ResponseContext;
import icu.lyt0628.qs.proto.GameReq;
import icu.lyt0628.qs.proto.GameResp;
import icu.lyt0628.qs.system.ClientLifecycleSystem;
import org.springframework.stereotype.Controller;
import reactor.core.publisher.Mono;

@Controller
public class LoginRequestHandler implements RequestHandler<LoginReqDto, LoginResp> {
    private final ClientLifecycleSystem clientLifecycleSystem;

    public LoginRequestHandler(ClientLifecycleSystem clientLifecycleSystem) {
        this.clientLifecycleSystem = clientLifecycleSystem;
    }

    @Override
    public Mono<LoginResp> handle(Object domain, RequestContext requestContext, ResponseContext responseContext) {
        LoginReqDto dto = (LoginReqDto) domain;

        return clientLifecycleSystem.login(requestContext.getClient(),"lyt0628", "123456")
                .then(Mono.just(new LoginResp(0, "ok", "lyt0628")));
    }


    private static final LoginMessageConvertor convertor = new LoginMessageConvertor();
    @Override
    public GameMessageConvertor<LoginReqDto, LoginResp> getConvertor() {
        return convertor;
    }

    private static class LoginMessageConvertor implements GameMessageConvertor<LoginReqDto, LoginResp>
    {

        @Override
        public LoginReqDto convert(GameReq gameReq) {

            return new LoginReqDto("lyt0628", "123456");
        }

        @Override
        public GameResp.Builder convert(GameResp.Builder builder, Object domain) {
            return builder;
        }
    }
}
