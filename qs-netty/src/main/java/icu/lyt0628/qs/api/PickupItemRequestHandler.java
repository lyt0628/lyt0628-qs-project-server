//package icu.lyt0628.qs.api;
//
//import icu.lyt0628.qs.api.dto.PickupItemReqDto;
//import icu.lyt0628.qs.api.dto.PickupItemRespDto;
//import icu.lyt0628.qs.api.request.GameMessageConvertor;
//import icu.lyt0628.qs.api.request.RequestContext;
//import icu.lyt0628.qs.api.request.RequestHandler;
//import icu.lyt0628.qs.api.request.ResponseContext;
//import icu.lyt0628.qs.core.system.PickableItemSystem;
//import icu.lyt0628.qs.proto.GameReq;
//import icu.lyt0628.qs.proto.GameResp;
//import org.springframework.stereotype.Controller;
//import reactor.core.publisher.Mono;
//
//@Controller
//public class PickupItemRequestHandler implements RequestHandler<PickupItemReqDto, PickupItemRespDto> {
//
//    private final PickableItemSystem pickableItemSystem;
//
//    public PickupItemRequestHandler(PickableItemSystem pickableItemSystem) {
//        this.pickableItemSystem = pickableItemSystem;
//    }
//
//    @Override
//    public Mono<PickupItemRespDto> handle(Object domain, RequestContext requestContext, ResponseContext responseContext) {
//        PickupItemReqDto data = (PickupItemReqDto) domain;
//        String entityId = data.getEntityId();
//
//        return pickableItemSystem.pickup(requestContext.getClient(), entityId)
//                .then(Mono.just(new PickupItemRespDto()));
//    }
//
//    private static final PickupItemRequestMessageConvertor convertor = new PickupItemRequestMessageConvertor();
//    @Override
//    public GameMessageConvertor<PickupItemReqDto, PickupItemRespDto> getConvertor() {
//        return convertor;
//    }
//
//    private static class PickupItemRequestMessageConvertor implements GameMessageConvertor<PickupItemReqDto, PickupItemRespDto>
//    {
//
//        @Override
//        public PickupItemReqDto convert(GameReq gameReq) {
//            PickupItemReqDto data = new PickupItemReqDto();
//            data.setEntityId(gameReq.getReference());
//            return data;
//        }
//
//        @Override
//        public GameResp.Builder convert(GameResp.Builder builder, Object domain) {
//            return builder;
//        }
//    }
//}
