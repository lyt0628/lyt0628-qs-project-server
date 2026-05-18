//package icu.lyt0628.qs.api;
//
//import icu.lyt0628.qs.api.dto.WeaponInstanceReqDto;
//import icu.lyt0628.qs.api.request.GameMessageConvertor;
//import icu.lyt0628.qs.api.request.RequestContext;
//import icu.lyt0628.qs.api.request.RequestHandler;
//import icu.lyt0628.qs.api.request.ResponseContext;
//import icu.lyt0628.qs.core.model.WeaponInstance;
//import icu.lyt0628.qs.core.service.WeaponService;
//import icu.lyt0628.qs.proto.GameReq;
//import icu.lyt0628.qs.proto.GameResp;
//import org.springframework.stereotype.Controller;
//import reactor.core.publisher.Mono;
//
//@Controller
//public class WeaponInstanceRequestHandler implements RequestHandler<WeaponInstanceReqDto, WeaponInstance> {
//
//    private final WeaponService weaponService;
//
//    public WeaponInstanceRequestHandler(WeaponService weaponService) {
//        this.weaponService = weaponService;
//    }
//
//    @Override
//    public Mono<WeaponInstance> handle(Object domain, RequestContext requestContext, ResponseContext responseContext) {
//        WeaponInstanceReqDto dto = (WeaponInstanceReqDto) domain;
//        String weaponId = dto.getWeaponId();
//
//        return weaponService.getWeaponInstance(weaponId);
//    }
//
//    private static final WeaponInstanceMessageConvertor convertor = new WeaponInstanceMessageConvertor();
//
//    @Override
//    public GameMessageConvertor<WeaponInstanceReqDto, WeaponInstance> getConvertor() {
//        return convertor;
//    }
//
//    private static class WeaponInstanceMessageConvertor
//            implements GameMessageConvertor<WeaponInstanceReqDto, WeaponInstance> {
//
//        @Override
//        public WeaponInstanceReqDto convert(GameReq gameReq) {
//            // 优先从 CS_WeaponInstance 消息获取，若不存在则回退到 Reference 字段（兼容旧版）
//            String weaponId;
//            weaponId = gameReq.getReference();
//            WeaponInstanceReqDto dto = new WeaponInstanceReqDto();
//            dto.setWeaponId(weaponId);
//            return dto;
//        }
//
//        @Override
//        public GameResp.Builder convert(GameResp.Builder builder, Object domain) {
//            WeaponInstance instance = (WeaponInstance) domain;
//
//            // 构建 Protobuf 消息
//            icu.lyt0628.qs.proto.model.item.v1.WeaponInstance.Builder protoBuilder = icu.lyt0628.qs.proto.model.item.v1.WeaponInstance.newBuilder();
//            if (instance.getId() != null) {
//                protoBuilder.setId(instance.getId());
//            }
//            if (instance.getClassId() != null) {
//                protoBuilder.setClassId(instance.getClassId());
//            }
//            protoBuilder.setLevel(instance.getLevel());
//            protoBuilder.setExp(instance.getExp());
//            protoBuilder.setAttackPower(instance.getAttackPower());
//            protoBuilder.setAttackPercent(instance.getAttackPercent());
//            protoBuilder.setMagicPower(instance.getMagicPower());
//            protoBuilder.setMagicPercent(instance.getMagicPercent());
//            protoBuilder.setCriticalRate(instance.getCriticalRate());
//
//            builder.setWeaponInstance(protoBuilder.build());
//            return builder;
//        }
//    }
//}