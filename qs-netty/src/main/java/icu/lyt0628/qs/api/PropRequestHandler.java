//package icu.lyt0628.qs.api;
//
//
//import icu.lyt0628.qs.api.dto.PropReqDto;
//import icu.lyt0628.qs.api.request.GameMessageConvertor;
//import icu.lyt0628.qs.api.request.RequestContext;
//import icu.lyt0628.qs.api.request.RequestHandler;
//import icu.lyt0628.qs.api.request.ResponseContext;
//import icu.lyt0628.qs.api.util.DtoUtils;
//import icu.lyt0628.qs.core.service.PropService;
//import icu.lyt0628.qs.model.item.HPEffectPropModel;
//import icu.lyt0628.qs.model.item.PropModel;
//import icu.lyt0628.qs.proto.GameReq;
//import icu.lyt0628.qs.proto.GameResp;
//import icu.lyt0628.qs.proto.model.item.v1.HpEffectPropData;
//import icu.lyt0628.qs.proto.model.item.v1.Prop;
//import org.springframework.stereotype.Controller;
//import reactor.core.publisher.Mono;
//
//@Controller
//public class PropRequestHandler implements RequestHandler<PropReqDto, PropModel> {
//    private final PropService propService;
//
//    public PropRequestHandler(PropService propService) {
//        this.propService = propService;
//    }
//
//    @Override
//    public Mono<PropModel> handle(Object domain, RequestContext requestContext, ResponseContext responseContext) {
//        PropReqDto data = (PropReqDto) domain;
//
//        return propService.getPropModel(data.getPropId());
//    }
//    private static final PropRequestHandlerMessageConvertor convertor = new PropRequestHandlerMessageConvertor();
//    @Override
//    public GameMessageConvertor<PropReqDto, PropModel> getConvertor() {
//        return convertor;
//    }
//
//    private static class PropRequestHandlerMessageConvertor implements GameMessageConvertor<PropReqDto, PropModel>
//    {
//
//        @Override
//        public PropReqDto convert(GameReq gameReq) {
//            return new PropReqDto(gameReq.getReference());
//        }
//
//        @Override
//        public GameResp.Builder convert(GameResp.Builder builder, Object domain) {
//            PropModel model = (PropModel) domain;
//            var dataBuilder = Prop.newBuilder()
//                    .setClassId(model.getClassId())
//                    .setIsDepletable(model.isDepletable())
//                    .setImplementType(DtoUtils.convert(model.getImplementType()))
//                    .setModule(model.getModule());
//            if(model instanceof HPEffectPropModel hpEffectPropModel){
//                dataBuilder.setHpEffectPropData(HpEffectPropData.newBuilder()
//                                .setHpRatio(hpEffectPropModel.getRadio())
//                                .setHpDelta(hpEffectPropModel.getDelta())
//                        .build());
//            }
//            builder.setProp(dataBuilder.build());
//            return builder;
//        }
//    }
//}
