//package icu.lyt0628.qs.api;
//
//import icu.lyt0628.qs.api.request.GameMessageConvertor;
//import icu.lyt0628.qs.api.request.RequestContext;
//import icu.lyt0628.qs.api.request.RequestHandler;
//import icu.lyt0628.qs.api.request.ResponseContext;
//import icu.lyt0628.qs.core.model.PlayerCharacterKey;
//import icu.lyt0628.qs.core.service.player.PlayerCharacterService;
//import icu.lyt0628.qs.model.player.PlayerCharacter;
//import icu.lyt0628.qs.proto.GameReq;
//import icu.lyt0628.qs.proto.GameResp;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.stereotype.Controller;
//import reactor.core.publisher.Mono;
//import top.kzre.neframework.core.Entity;
//import top.kzre.negame.util.ClientEntityUtils;
//
//import java.util.Optional;
//
//@Slf4j
//@Controller
//public class PlayerCharacterRequestHandler implements RequestHandler<PlayerCharacterKey, PlayerCharacter> {
//    private final PlayerCharacterService playerCharacterService;
//
//    public PlayerCharacterRequestHandler(PlayerCharacterService playerCharacterService) {
//        this.playerCharacterService = playerCharacterService;
//        log.info("PlayerCharacterRequestHandler initialized");
//    }
//
//    @Override
//    public Mono<PlayerCharacter> handle(Object domain, RequestContext requestContext, ResponseContext responseContext) {
//        PlayerCharacterKey key = (PlayerCharacterKey) domain;
//        Entity client = requestContext.getClient();
//        Optional<String> playerOpt = ClientEntityUtils.findPlayerId(client);
//        if(playerOpt.isEmpty()){
//            return Mono.error(new IllegalStateException()   );
//        }
//        String playerId = playerOpt.get();
//        log.debug("Handling player character request: characterId={}, playerId={}", key.characterId(), playerId);
//
//        return playerCharacterService.getPlayerCharacter(playerId, key.characterId())
//                .doOnNext(pc -> log.info("Player character loaded: playerId={}, characterId={}, level={}, exp={}",
//                        playerId, key.characterId(), pc.getLevel(), pc.getExp()))
//                .doOnError(error -> log.error("Failed to load player character: playerId={}, characterId={}",
//                        playerId, key.characterId(), error));
//    }
//
//    private static final PlayerCharacterRequestHandlerGameMessageConvertor convertor = new PlayerCharacterRequestHandlerGameMessageConvertor();
//
//    @Override
//    public GameMessageConvertor<PlayerCharacterKey, PlayerCharacter> getConvertor() {
//        return convertor;
//    }
//
//    private static class PlayerCharacterRequestHandlerGameMessageConvertor implements GameMessageConvertor<PlayerCharacterKey, PlayerCharacter> {
//
//        @Override
//        public PlayerCharacterKey convert(GameReq gameReq) {
//            log.debug("Converting GameReq to PlayerCharacterKey, reference={}", gameReq.getReference());
//            return new PlayerCharacterKey("", gameReq.getReference());
//        }
//
//        @Override
//        public GameResp.Builder convert(GameResp.Builder builder, Object domain) {
//            PlayerCharacter playerCharacter = (PlayerCharacter) domain;
//            log.debug("Converting PlayerCharacter to GameResp, level={}, exp={}",
//                    playerCharacter.getLevel(), playerCharacter.getExp());
//            builder.setPlayerCharacter(icu.lyt0628.qs.proto.model.player.v1.PlayerCharacter.newBuilder()
//                    .setLevel(playerCharacter.getLevel())
//                    .setExp(playerCharacter.getExp())
//                    .build());
//            return builder;
//        }
//    }
//}