//package icu.lyt0628.qs.api;
//
//import icu.lyt0628.qs.api.dto.GenericCharacterReqDto;
//import icu.lyt0628.qs.api.dto.GenericCharacterRespDto;
//import icu.lyt0628.qs.api.request.GameMessageConvertor;
//import icu.lyt0628.qs.api.request.RequestContext;
//import icu.lyt0628.qs.api.request.RequestHandler;
//import icu.lyt0628.qs.api.request.ResponseContext;
//import icu.lyt0628.qs.core.service.CombaterService;
//import icu.lyt0628.qs.core.service.GenericCharacterService;
//import icu.lyt0628.qs.proto.GameReq;
//import icu.lyt0628.qs.proto.GameResp;
//import icu.lyt0628.qs.proto.model.character.v1.GenericCharacter;
//import icu.lyt0628.qs.proto.model.combat.v1.Combater;
//import icu.lyt0628.qs.proto.msg.v1.GenericCharacterResp;
//import org.springframework.stereotype.Controller;
//import reactor.core.publisher.Mono;
//
///**
// * 请求 GenericCharacter 的配置数据
// */
//@Controller
//public class GenericCharacterRequestHandler
//    implements RequestHandler<GenericCharacterReqDto, GenericCharacterRespDto> {
//
//    private final GenericCharacterService genericCharacterService;
//    private final CombaterService combaterService;
//
//    public GenericCharacterRequestHandler(GenericCharacterService genericCharacterService, CombaterService combaterService) {
//        this.genericCharacterService = genericCharacterService;
//        this.combaterService = combaterService;
//    }
//
//
//    @Override
//    public Mono<GenericCharacterRespDto> handle(Object domain, RequestContext requestContext, ResponseContext responseContext) {
//        GenericCharacterReqDto req = (GenericCharacterReqDto) domain;
//        String entityRid = req.getEntityRid();
//        // 根据实体id查询 GenericCharacter 配置
////        return  Mono.just(new GenericCharacterRespDto());
//        return genericCharacterService.getGenericCharacterByEntityRid(entityRid)
//                .flatMap(chara->{
//                    var dto = new GenericCharacterRespDto();
//                    dto.setCharacter(chara);
//                    if(chara.isCombater()){
//                        // 如果是战斗者就添加战斗者的数据
//                        return combaterService.getCombaterByEntityRid(entityRid)
//                                .map(combater -> {
//                                    dto.setCombaterModel(combater);
//                                    return dto;
//                                });
//                    }else {
//                        return Mono.just(dto);
//                    }
//                });
//    }
//
//
//    private static final GenericCharacterMessageConvertor convertor = new GenericCharacterMessageConvertor();
//    @Override
//    public GameMessageConvertor<GenericCharacterReqDto, GenericCharacterRespDto> getConvertor() {
//        return convertor;
//    }
//
//    private static class GenericCharacterMessageConvertor
//        implements GameMessageConvertor<GenericCharacterReqDto, GenericCharacterRespDto>
//    {
//
//        @Override
//        public GenericCharacterReqDto convert(GameReq gameReq) {
//            String entityId = gameReq.getReference();
//            return new GenericCharacterReqDto(entityId);
//        }
//
//        @Override
//        public GameResp.Builder convert(GameResp.Builder builder, Object domain) {
//            GenericCharacterRespDto dto = (GenericCharacterRespDto) domain;
//            var c = dto.getCharacter();
//
//            var respBuilder = GenericCharacterResp.newBuilder();
//            respBuilder.setCharacter(GenericCharacter.newBuilder()
//                            .setCharacterId(c.getCharacterId())
//                            .setLevel(c.getLevel())
//                            .setScript(c.getScript())
//                            .setIsCombater(c.isCombater())
//                            .setIsAgent(c.isAgent())
//                            .setWeaponId(c.getWeaponId()));
//           if(c.isCombater()){
//               var combater = dto.getCombaterModel();
//               respBuilder.setCombater(Combater.newBuilder()
//                               .setHealth(combater.getHealth())
//                               .setMana(combater.getMana())
//                               .setAttackPower(combater.getAttackPower())
//                               .setMagicPower(combater.getMagicPower())
//                               .setDefence(combater.getDefence())
//                               .setMagicDefence(combater.getMagicDefence())
//                       .build());
//           }
//            builder.setGenericCharacterResp(respBuilder.build());
//            return builder;
//        }
//    }
//}
