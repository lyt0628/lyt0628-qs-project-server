//package icu.lyt0628.qs.api;
//
//import icu.lyt0628.qs.api.request.GameMessageConvertor;
//import icu.lyt0628.qs.api.request.RequestContext;
//import icu.lyt0628.qs.api.request.RequestHandler;
//import icu.lyt0628.qs.api.request.ResponseContext;
//import icu.lyt0628.qs.core.model.AgentCharacterInstance;
//import icu.lyt0628.qs.core.service.AgentCharacterService;
//import icu.lyt0628.qs.proto.GameReq;
//import icu.lyt0628.qs.proto.GameResp;
//import icu.lyt0628.qs.proto.model.character.v1.AgentCharacter;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.stereotype.Controller;
//import reactor.core.publisher.Mono;
//
//@Slf4j
//@Controller
//public class AgentCharacterRequestHandler implements RequestHandler<String, AgentCharacterInstance> {
//    private final AgentCharacterService agentCharacterService;
//
//    public AgentCharacterRequestHandler(AgentCharacterService agentCharacterService) {
//        this.agentCharacterService = agentCharacterService;
//        log.info("AgentCharacterRequestHandler initialized");
//    }
//
//    @Override
//    public Mono<AgentCharacterInstance> handle(Object domain, RequestContext requestContext, ResponseContext responseContext) {
//        String entityRid = (String) domain;
//        log.debug("Handling request for AgentCharacter, entityRid: {}", entityRid);
//        return agentCharacterService.getAgentCharacterInstance(entityRid)
//                .doOnNext(instance -> log.info("AgentCharacter request handled successfully: entityRid={}, characterId={}, level={}",
//                        entityRid, instance.characterId(), instance.level()))
//                .doOnError(error -> log.error("AgentCharacter request failed, entityRid={}", entityRid, error));
//    }
//
//    private static final AgentCharacterRequestHandlerGameMessageConvertor convertor = new AgentCharacterRequestHandlerGameMessageConvertor();
//
//    @Override
//    public GameMessageConvertor<String, AgentCharacterInstance> getConvertor() {
//        return convertor;
//    }
//
//    private static class AgentCharacterRequestHandlerGameMessageConvertor
//            implements GameMessageConvertor<String, AgentCharacterInstance> {
//
//        @Override
//        public String convert(GameReq gameReq) {
//            String reference = gameReq.getReference();
//            log.debug("Converting GameReq to entityRid: {}", reference);
//            return reference;
//        }
//
//        @Override
//        public GameResp.Builder convert(GameResp.Builder builder, Object domain) {
//            AgentCharacterInstance data = (AgentCharacterInstance) domain;
//            log.debug("Converting AgentCharacterInstance to GameResp: characterId={}, level={}, script={}",
//                    data.characterId(), data.level(), data.script());
//            builder.setAgentCharacter(AgentCharacter.newBuilder()
//                    .setCharacterId(data.characterId())
//                    .setLevel(data.level())
//                    .setScript(data.script())
//                    .putAllActions(data.actions())
//                    .build());
//            return builder;
//        }
//    }
//}