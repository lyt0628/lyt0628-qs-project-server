//package icu.lyt0628.qs.api;
//
//import icu.lyt0628.qs.api.dto.WeaponDto;
//import icu.lyt0628.qs.api.dto.WeaponReqDto;
//import icu.lyt0628.qs.api.request.GameMessageConvertor;
//import icu.lyt0628.qs.api.request.RequestContext;
//import icu.lyt0628.qs.api.request.RequestHandler;
//import icu.lyt0628.qs.api.request.ResponseContext;
//import icu.lyt0628.qs.api.util.DtoUtils;
//import icu.lyt0628.qs.core.service.WeaponService;
//import icu.lyt0628.qs.proto.GameReq;
//import icu.lyt0628.qs.proto.GameResp;
//import icu.lyt0628.qs.proto.model.item.v1.Weapon;
//import org.apache.commons.lang3.StringUtils;
//import org.springframework.stereotype.Controller;
//import reactor.core.publisher.Mono;
//
///**
// * 武器享元资源
// *
// * 用于实例的请求和用于UI 的请求需要分开设计
// */
//@Controller
//public class WeaponRequestHandler
//    implements RequestHandler<WeaponReqDto, WeaponDto> {
//
//    private final WeaponService weaponService;
//
//    public WeaponRequestHandler(WeaponService weaponService) {
//        this.weaponService = weaponService;
//    }
//
//    @Override
//    public Mono<WeaponDto> handle(Object domain, RequestContext requestContext, ResponseContext responseContext) {
//        WeaponReqDto dto = (WeaponReqDto) domain;
//        String classId = dto.getClassId();
//        return weaponService.getWeaponModel(classId)
//                .map(model -> {
//                    WeaponDto ret = new WeaponDto();
//                    ret.setClassId(classId);
//                    ret.setType(model.getType());
//                    ret.setImplementType(model.getImplementType());
//                    ret.setImage(model.getImagePath());
//                    ret.setPrefab(model.getPrefabPath());
//                    ret.setModule(model.getModule());
//                    return ret;
//                });
//    }
//    private static final WeaponMessageConvertor convertor = new WeaponMessageConvertor();
//    @Override
//    public GameMessageConvertor<WeaponReqDto, WeaponDto> getConvertor() {
//        return convertor;
//    }
//
//    private static class WeaponMessageConvertor implements GameMessageConvertor<WeaponReqDto, WeaponDto>
//    {
//
//        @Override
//        public WeaponReqDto convert(GameReq gameReq) {
//            WeaponReqDto dto = new WeaponReqDto();
//            String classId = gameReq.getReference();
//            dto.setClassId(classId);
//            return dto;
//        }
//
//        @Override
//        public GameResp.Builder convert(GameResp.Builder builder, Object domain) {
//            WeaponDto data = (WeaponDto) domain;
//            String description = data.getDescription() != null ? data.getDescription() : "";
//            Weapon.Builder weaponBuilder = Weapon.newBuilder()
//                    .setClassId(data.getClassId())
//                    .setType(DtoUtils.convert(data.getType()))
//                    .setImplementType(DtoUtils.convert(data.getImplementType()));
//            if(StringUtils.isNotBlank(data.getModule())){
//                weaponBuilder.setModule(data.getModule());
//            }
//
//            builder.setWeapon(weaponBuilder.build());
//            return builder;
//        }
//
//    }
//}
