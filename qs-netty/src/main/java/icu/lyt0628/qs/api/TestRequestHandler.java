//package icu.lyt0628.qs.api;
//
//import icu.lyt0628.qs.api.request.GameMessageConvertor;
//import icu.lyt0628.qs.api.request.RequestContext;
//import icu.lyt0628.qs.api.request.RequestHandler;
//import icu.lyt0628.qs.api.request.ResponseContext;
//import icu.lyt0628.qs.proto.GameReq;
//import icu.lyt0628.qs.proto.GameResp;
//import org.springframework.stereotype.Controller;
//import reactor.core.publisher.Mono;
//
//@Controller
//public class TestRequestHandler implements RequestHandler<Integer, Integer> {
//    @Override
//    public Mono<Integer> handle(Object domain, RequestContext requestContext, ResponseContext responseContext) {
//
//        return Mono.just(1);
//    }
//
//    private static final TestRequestHandlerGameMessageConvertor convertor = new TestRequestHandlerGameMessageConvertor();
//    @Override
//    public GameMessageConvertor<Integer, Integer> getConvertor() {
//        return convertor;
//    }
//
//    private static class TestRequestHandlerGameMessageConvertor implements GameMessageConvertor<Integer, Integer>
//    {
//
//        @Override
//        public Integer convert(GameReq gameReq) {
//            return 0;
//        }
//
//        @Override
//        public GameResp.Builder convert(GameResp.Builder builder, Object domain) {
//            return builder;
//        }
//    }
//}
