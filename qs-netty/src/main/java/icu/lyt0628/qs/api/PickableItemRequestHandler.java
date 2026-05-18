//package icu.lyt0628.qs.api;
//
//import icu.lyt0628.qs.api.dto.PickableItemReqDto;
//import icu.lyt0628.qs.api.request.GameMessageConvertor;
//import icu.lyt0628.qs.api.request.RequestContext;
//import icu.lyt0628.qs.api.request.RequestHandler;
//import icu.lyt0628.qs.api.request.ResponseContext;
//import icu.lyt0628.qs.api.util.DtoUtils;
//import icu.lyt0628.qs.core.service.entity.PickableItemService;
//import icu.lyt0628.qs.model.entity.PickableItem;
//import icu.lyt0628.qs.proto.GameReq;
//import icu.lyt0628.qs.proto.GameResp;
//import icu.lyt0628.qs.proto.msg.v1.CS_PickableItem;
//import org.springframework.stereotype.Component;
//import reactor.core.publisher.Mono;
//
//@Component
//public class PickableItemRequestHandler implements RequestHandler<PickableItemReqDto, PickableItem> {
//    private final PickableItemService pickableItemService;
//
//    public PickableItemRequestHandler(PickableItemService pickableItemService) {
//        this.pickableItemService = pickableItemService;
//    }
//
//    @Override
//    public Mono<PickableItem> handle(Object domain, RequestContext requestContext, ResponseContext responseContext) {
//        PickableItemReqDto data = (PickableItemReqDto) domain;
//        return pickableItemService.getByEntityRid(data.getEntityRid());
//    }
//
//    private static final PickableItemRequestMessageConvertor convertor = new PickableItemRequestMessageConvertor();
//    @Override
//    public GameMessageConvertor<PickableItemReqDto, PickableItem> getConvertor() {
//        return convertor;
//    }
//
//    private static class PickableItemRequestMessageConvertor implements GameMessageConvertor<PickableItemReqDto, PickableItem>
//    {
//
//        @Override
//        public PickableItemReqDto convert(GameReq gameReq) {
//            return new PickableItemReqDto(gameReq.getReference());
//        }
//
//        @Override
//        public GameResp.Builder convert(GameResp.Builder builder, Object domain) {
//            PickableItem data = (PickableItem) domain;
//            builder.setCsPickableItem(CS_PickableItem.newBuilder()
//                    .setItemId(data.getItemId())
//                    .setItemClassId(data.getItemClassId())
//                    .setItemType(DtoUtils.convert(data.getItemType()))
//                    .build());
//            return builder;
//        }
//    }
//}
