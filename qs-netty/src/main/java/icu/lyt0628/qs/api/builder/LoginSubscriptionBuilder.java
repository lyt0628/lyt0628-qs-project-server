package icu.lyt0628.qs.api.builder;


import icu.lyt0628.qs.api.dto.LoginReqDto;
import icu.lyt0628.qs.api.dto.LoginResp;
import icu.lyt0628.qs.proto.GameReq;
import icu.lyt0628.qs.proto.GameResp;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("prototype")
public class LoginSubscriptionBuilder
            extends AbstractSubscriptionBuilder<LoginReqDto, LoginResp> {
    @Override
    protected String doBuildPath(String parentPath) {
        return parentPath + ".login";
    }

    @Override
    protected GameResp.Builder doBuildResp(GameResp.Builder builder, LoginResp domain) {


//        builder.setLogin(GameEventRespProto.LoginResp.newBuilder()
//                        .setOpCode(domain.opCode())
//                        .setMessage(domain.message())
//                        .setToken(domain.token())
//                .build());
        return builder;
    }

    @Override
    protected LoginReqDto extractReq(GameReq req) {
        var loginReq = req.getCertificate();
        var uid = loginReq.getPhone();
        var pwd = loginReq.getPassword();
        return new LoginReqDto(uid, pwd);
    }
}
