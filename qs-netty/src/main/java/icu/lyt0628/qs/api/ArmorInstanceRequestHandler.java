//package icu.lyt0628.qs.api;
//
//import icu.lyt0628.qs.api.request.GameMessageConvertor;
//import icu.lyt0628.qs.api.request.RequestContext;
//import icu.lyt0628.qs.api.request.RequestHandler;
//import icu.lyt0628.qs.api.request.ResponseContext;
//import icu.lyt0628.qs.api.util.DtoUtils;
//import icu.lyt0628.qs.core.model.ArmorInstance;
//import icu.lyt0628.qs.core.service.ArmorService;
//import icu.lyt0628.qs.proto.GameReq;
//import icu.lyt0628.qs.proto.GameResp;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.stereotype.Controller;
//import reactor.core.publisher.Mono;
//
//@Slf4j
//@Controller
//public class ArmorInstanceRequestHandler implements RequestHandler<String, ArmorInstance> {
//
//    private final ArmorService armorService;
//
//    public ArmorInstanceRequestHandler(ArmorService armorService) {
//        this.armorService = armorService;
//        log.info("ArmorInstanceRequestHandler initialized");
//    }
//
//    @Override
//    public Mono<ArmorInstance> handle(Object domain, RequestContext requestContext, ResponseContext responseContext) {
//        String armorId = (String) domain;
//        log.debug("Handling armor instance request, armorId={}", armorId);
//        return armorService.getArmorInstance(armorId)
//                .doOnNext(inst -> log.info("Armor instance loaded: id={}, classId={}, level={}",
//                        inst.id(), inst.classId(), inst.level()))
//                .doOnError(err -> log.error("Failed to load armor instance: armorId={}", armorId, err));
//    }
//
//    private static final ArmorInstanceRequestHandlerGameMessageConvertor convertor =
//            new ArmorInstanceRequestHandlerGameMessageConvertor();
//
//    @Override
//    public GameMessageConvertor<String, ArmorInstance> getConvertor() {
//        return convertor;
//    }
//
//    private static class ArmorInstanceRequestHandlerGameMessageConvertor
//            implements GameMessageConvertor<String, ArmorInstance> {
//
//        @Override
//        public String convert(GameReq gameReq) {
//            String reference = gameReq.getReference();
//            log.debug("Converting GameReq to armorId: {}", reference);
//            return reference;
//        }
//
//        @Override
//        public GameResp.Builder convert(GameResp.Builder builder, Object domain) {
//            ArmorInstance armor = (ArmorInstance) domain;
//            log.debug("Converting ArmorInstance to GameResp: id={}, classId={}, level={}",
//                    armor.id(), armor.classId(), armor.level());
//
//            // 假设已生成的 proto 类 ArmorInstanceProto 在指定包中
//            icu.lyt0628.qs.proto.model.item.v1.ArmorInstance proto = icu.lyt0628.qs.proto.model.item.v1.ArmorInstance.newBuilder()
//                    .setId(armor.id())
//                    .setClassId(armor.classId())
//                    .setArmorType(DtoUtils.convert(armor.armorType())) // 枚举转换
//                    .setSlot(DtoUtils.convert(armor.slot()))
//                    .setLevel(armor.level())
//                    .setExp(armor.exp())
//                    .setHealthPercent(armor.healthPercent())
//                    .setDefensePercent(armor.defensePercent())
//                    .setMagicDefensePercent(armor.magicDefensePercent())
//                    .build();
//
//            builder.setArmorInstance(proto);
//            return builder;
//        }
//    }
//}