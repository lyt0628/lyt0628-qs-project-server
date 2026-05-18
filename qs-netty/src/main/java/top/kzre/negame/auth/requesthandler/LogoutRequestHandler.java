//package top.kzre.negame.auth.requesthandler;
//
//import icu.lyt0628.qs.proto.msg.auth.v2.LogoutResponse;
//import reactor.core.publisher.Mono;
//import top.kzre.neframework.common.Empty;
//import top.kzre.neframework.common.util.Entity;
//import top.kzre.neframework.config.RequestMapping;
//import top.kzre.neframework.network.RequestContext;
//import top.kzre.neframework.network.RequestHandler;
//import top.kzre.negame.auth.AuthService;
//import top.kzre.negame.constant.SessionAttrKeys;
//import top.kzre.negame.net.util.SimpleProtoOutMessageMapper;
//
//import java.util.Optional;
//
//@RequestMapping(path = "auth/logout", mapperClass =  SimpleProtoOutMessageMapper.class)
//public class LogoutRequestHandler implements RequestHandler<Empty, LogoutResponse> {
//
//    private final AuthService authService;
//
//    public LogoutRequestHandler(AuthService authService) {
//        this.authService = authService;
//    }
//
//    @Override
//    public Mono<LogoutResponse> handle(Empty ignored, RequestContext context) {
//        Optional<Entity> clientOpt = context.getSession()
//                .attr(SessionAttrKeys.CLIENT)
//                .get();
//
//        return clientOpt.map(entity -> authService.logout(entity)
//                .then(Mono.just(LogoutResponse.newBuilder()
//                        .setSuccess(true)
//                        .setMessage("登出成功")
//                        .build()))
//                .onErrorResume(error -> Mono.just(LogoutResponse.newBuilder()
//                        .setSuccess(false)
//                        .setMessage(error.getMessage() != null ? error.getMessage() : "登出失败")
//                        .build()))).orElseGet(() -> Mono.just(LogoutResponse.newBuilder()
//                .setSuccess(false)
//                .setMessage("连接失效，无法登出")
//                .build()));
//
//    }
//
//
//}