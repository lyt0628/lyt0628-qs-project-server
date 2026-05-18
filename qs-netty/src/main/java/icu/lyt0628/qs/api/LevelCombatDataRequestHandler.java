//package icu.lyt0628.qs.api;
//
//import icu.lyt0628.negame.core.combat.CombatDataModel;
//import icu.lyt0628.qs.api.request.GameMessageConvertor;
//import icu.lyt0628.qs.api.request.RequestContext;
//import icu.lyt0628.qs.api.request.RequestHandler;
//import icu.lyt0628.qs.api.request.ResponseContext;
//import icu.lyt0628.qs.core.model.LevelCharacterKey;
//import icu.lyt0628.qs.core.service.LevelCombatDataService;
//import icu.lyt0628.qs.proto.GameReq;
//import icu.lyt0628.qs.proto.GameResp;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.stereotype.Controller;
//import reactor.core.publisher.Mono;
//
//@Slf4j
//@Controller
//public class LevelCombatDataRequestHandler implements RequestHandler<LevelCharacterKey, CombatDataModel> {
//    private final LevelCombatDataService levelCombatDataService;
//
//    public LevelCombatDataRequestHandler(LevelCombatDataService levelCombatDataService) {
//        this.levelCombatDataService = levelCombatDataService;
//    }
//
//    @Override
//    public Mono<CombatDataModel> handle(Object domain, RequestContext requestContext, ResponseContext responseContext) {
//        LevelCharacterKey key = (LevelCharacterKey) domain;
//        log.info("[LevelCombatData] Request received: characterId={}, level={}", key.characterId(), key.level());
//        return levelCombatDataService.getCombatData(key)
//                .map(data -> {
//                    var snapshot = new CombatDataModel(
//                            data.getHealth(), data.getMana(),
//                            data.getAttackPower(), data.getMagicPower(),
//                            data.getDefense(), data.getMagicDefense(),
//                            data.getCriticalRate()
//                    );
//                    log.debug("[LevelCombatData] Returning snapshot for characterId={}, level={}", key.characterId(), key.level());
//                    return snapshot;
//                });
//    }
//
//    private static final LevelCombatDataRequestHandlerGameMessageConvertor convertor = new LevelCombatDataRequestHandlerGameMessageConvertor();
//
//    @Override
//    public GameMessageConvertor<LevelCharacterKey, CombatDataModel> getConvertor() {
//        return convertor;
//    }
//
//    private static class LevelCombatDataRequestHandlerGameMessageConvertor
//            implements GameMessageConvertor<LevelCharacterKey, CombatDataModel> {
//
//        @Override
//        public LevelCharacterKey convert(GameReq gameReq) {
//            icu.lyt0628.qs.proto.model.character.v1.LevelCharacterKey protoKey = gameReq.getLevelCharacterKey();
//            return new LevelCharacterKey(protoKey.getCharacterId(), protoKey.getLevel());
//        }
//
//        @Override
//        public GameResp.Builder convert(GameResp.Builder builder, Object domain) {
//            CombatDataModel snapshot = (CombatDataModel) domain;
//            icu.lyt0628.qs.proto.model.combat.v1.CombatDataSnapshot protoSnapshot = icu.lyt0628.qs.proto.model.combat.v1.CombatDataSnapshot.newBuilder()
//                    .setHealth(snapshot.health())
//                    .setMana(snapshot.mana())
//                    .setAttackPower(snapshot.attackPower())
//                    .setMagicPower(snapshot.magicPower())
//                    .setDefence(snapshot.defense())
//                    .setMagicDefence(snapshot.magicDefense())
//                    .setCriticalRate(snapshot.criticalRate())
//                    .build();
//            builder.setCombatDataSnapshot(protoSnapshot);
//            return builder;
//        }
//    }
//}