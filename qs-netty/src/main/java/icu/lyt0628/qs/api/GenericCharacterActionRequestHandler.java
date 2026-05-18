//package icu.lyt0628.qs.api;
//
//import icu.lyt0628.qs.api.dto.GenericCharacterAction;
//import icu.lyt0628.qs.api.dto.GenericCharacterActionReqDto;
//import icu.lyt0628.qs.api.dto.GenericCharacterActionRespDto;
//import icu.lyt0628.qs.api.request.GameMessageConvertor;
//import icu.lyt0628.qs.api.request.RequestContext;
//import icu.lyt0628.qs.api.request.RequestHandler;
//import icu.lyt0628.qs.api.request.ResponseContext;
//import icu.lyt0628.qs.api.util.DtoUtils;
//import icu.lyt0628.qs.core.system.GenericCharacterSystem;
//import icu.lyt0628.qs.proto.GameReq;
//import icu.lyt0628.qs.proto.GameResp;
//import icu.lyt0628.qs.proto.msg.v1.CS_GenericCharacterAction;
//import org.springframework.stereotype.Controller;
//import reactor.core.publisher.Mono;
//
//@Controller
//public class GenericCharacterActionRequestHandler implements RequestHandler<GenericCharacterActionReqDto, GenericCharacterActionRespDto> {
//    private final GenericCharacterSystem genericCharacterSystem;
//
//    public GenericCharacterActionRequestHandler(GenericCharacterSystem genericCharacterSystem) {
//        this.genericCharacterSystem = genericCharacterSystem;
//    }
//
//    @Override
//    public Mono<GenericCharacterActionRespDto> handle(Object domain, RequestContext requestContext, ResponseContext responseContext) {
//        GenericCharacterActionReqDto dto = (GenericCharacterActionReqDto) domain;
//        GenericCharacterAction action = dto.getAction();
//        if (action == GenericCharacterAction.USE_WEAPON_LIGHT_ATTACK) {
//            genericCharacterSystem.useWeaponLightAttack(requestContext.getClient(),
//                            dto.getEntityId(), dto.getTargetIds(), dto.getStage())
//                    .subscribe();
//        }
//        return Mono.empty();
//    }
//    private static final GenericCharacterActionMessageConvertor convertor = new GenericCharacterActionMessageConvertor();
//    @Override
//    public GameMessageConvertor<GenericCharacterActionReqDto, GenericCharacterActionRespDto> getConvertor() {
//        return convertor;
//    }
//
//    private static class GenericCharacterActionMessageConvertor
//        implements GameMessageConvertor<GenericCharacterActionReqDto, GenericCharacterActionRespDto>
//    {
//
//        @Override
//        public GenericCharacterActionReqDto convert(GameReq gameReq) {
//            GenericCharacterActionReqDto data = new GenericCharacterActionReqDto();
//            CS_GenericCharacterAction dto = gameReq.getCsGenericCharacterAction();
//            var action = DtoUtils.convert(dto.getAction());
//            data.setAction(action);
//            data.setEntityId(dto.getEntityId());
//
//            if(action == GenericCharacterAction.USE_WEAPON_LIGHT_ATTACK){
//                data.setStage(DtoUtils.convert(dto.getSkillStage()));
//                data.setTargetIds(dto.getTargetIdsList().toArray(new String[0]));
//            }
//            return data;
//        }
//
//        @Override
//        public GameResp.Builder convert(GameResp.Builder builder, Object domain) {
//            return builder;
//        }
//
//
//    }
//}
